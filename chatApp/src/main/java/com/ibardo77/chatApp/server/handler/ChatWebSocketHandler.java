package com.ibardo77.chatApp.server.handler;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ibardo77.chatApp.model.Message;
import com.ibardo77.chatApp.model.MessagePayload;
import com.ibardo77.chatApp.model.User;
import com.ibardo77.chatApp.repository.MessageRepository;
import com.ibardo77.chatApp.repository.UserRepository;
import com.ibardo77.chatApp.service.UserStatusService;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;


import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {


    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    private final UserStatusService userStatusService;

    /*
    ObjectMapper mapper = new ObjectMapper();
ObjectMapper, Jackson kütüphanesinden gelir.
JSON ↔ Java Nesnesi dönüşümü için en yaygın kullanılan araçtır.
 Ne işe yarar?
JSON string → Java objesi çevirir (readValue)
Java objesi → JSON string yapar (writeValueAsString)
     */
    private final ObjectMapper mapper;
    private final Map<Long, WebSocketSession> userSessions = new ConcurrentHashMap<>();

    public ChatWebSocketHandler(UserRepository userRepository, MessageRepository messageRepository, UserStatusService userStatusService, ObjectMapper mapper) {
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
        this.userStatusService = userStatusService;
        this.mapper = mapper;
    }


    //Kullanıcı bağlanınca çağrılır. Oturumu Map'e ekler.


    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Long userId = extractUserId(session);
        userSessions.put(userId, session);
        System.out.println("Kullanıcı bağlandı: " + userId);

        //online durumu için
      /*  User user = userRepository.findById(userId).orElseThrow();
        user.setOnline(true);
        userRepository.save(user);
        userRepository.flush(); //  bunu eklersek veritabanına anında yazılır
        System.out.println("Flush sonrası DB'deki değer: " + userRepository.findById(userId).get().isOnline());
        User checkUser = userRepository.findById(userId).orElseThrow();
        System.out.println("Flush sonrası DB'deki değer (yeniden fetch): " + checkUser.isOnline());

       */

        userStatusService.markOnline(userId); //  işlem artık transactional ve dışarıda

//  Yeni gelen kullanıcıya, diğerlerinin online durumlarını gönderir
        sendInitialOnlineStatuses(session, userId);


        broadcastOnlineStatus(userId, true);
    }

    //Kullanıcıdan gelen mesajı alır.
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        System.out.println(" Gelen ham mesaj: " + payload);

        MessagePayload msg = mapper.readValue(payload, MessagePayload.class);
        System.out.println(" MessagePayload çözüldü: from=" + msg.getFrom() + ", to=" + msg.getTo() + ", text=" + msg.getText() + ", timestamp=" + msg.getTimeStamp());

        if ("seen".equals(msg.getType())) {
            WebSocketSession senderSession = userSessions.get(msg.getTo());
            if (senderSession != null && senderSession.isOpen()) {
                String seenNotice = mapper.writeValueAsString(msg);
                senderSession.sendMessage(new TextMessage(seenNotice));
                System.out.println(" Seen bilgisi gönderildi → " + msg.getTo());
            }
            return;
        }

        // Kullanıcıları getirir
        User sender = userRepository.findById(msg.getFrom()).orElse(null);
        User receiver = userRepository.findById(msg.getTo()).orElse(null);

        if (sender == null || receiver == null) {
            System.err.println(" Kullanıcılardan biri bulunamadı. Sender: " + sender + ", Receiver: " + receiver);
            return;
        }

        // Yeni mesaj nesnesi oluşturur
        Message newMessage = new Message();
        newMessage.setSender(sender);
        newMessage.setReceiver(receiver);
        newMessage.setContent(msg.getText());
        newMessage.setSeen(false);

        //  Zaman parse et
        if (msg.getTimeStamp() != null) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ISO_DATE_TIME;
                LocalDateTime parsedTime = LocalDateTime.parse(msg.getTimeStamp(), formatter);
                newMessage.setTimeStamp(parsedTime);
                System.out.println(" Timestamp parse edildi: " + parsedTime);
            } catch (Exception e) {
                System.err.println(" Timestamp parse hatası: " + e.getMessage());
                newMessage.setTimeStamp(LocalDateTime.now());
            }
        } else {
            System.out.println(" Timestamp yok, şimdi atanıyor.");
            newMessage.setTimeStamp(LocalDateTime.now());
        }

        // Veritabanına kaydet
        try {
            messageRepository.save(newMessage);
            messageRepository.flush(); // 🔥 Zorla veritabanına yaz
            System.out.println("✅ Mesaj kaydedildi: " + newMessage.getContent());
        } catch (Exception e) {
            System.err.println("⛔ Veritabanına kaydedilirken hata: " + e.getMessage());
        }

        // Alıcıya mesaj göndermek içim
        WebSocketSession receiverSession = userSessions.get(msg.getTo());
        if (receiverSession != null && receiverSession.isOpen()) {
            try {
                String msgToSend = mapper.writeValueAsString(msg);
                receiverSession.sendMessage(new TextMessage(msgToSend));
                System.out.println(" Mesaj alıcıya gönderildi: " + msg.getTo());
            } catch (Exception e) {
                System.err.println(" Mesaj gönderilemedi: " + e.getMessage());
            }
        } else {
            System.out.println(" Kullanıcı çevrimdışı: " + msg.getTo());
        }
    }


    private void broadcastOnlineStatus(Long userId, boolean isOnline) throws IOException {

        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "status");
        payload.put("userId", userId);
        payload.put("online", isOnline);

        String json = mapper.writeValueAsString(payload);

        for (WebSocketSession s : userSessions.values()) {
            synchronized (s) {
                if (s.isOpen()) {
                    try {
                        s.sendMessage(new TextMessage(json));
                    } catch (IOException e) {
                        System.err.println("Mesaj gönderilemedi: " + e.getMessage());
                    }
                }
            }
        }
    }

    private void sendInitialOnlineStatuses(WebSocketSession session, Long newUserId) throws IOException {
        for (Map.Entry<Long, WebSocketSession> entry : userSessions.entrySet()) {
            Long otherUserId = entry.getKey();
            if (!otherUserId.equals(newUserId)) {
                Map<String, Object> payload = new HashMap<>();
                payload.put("type", "status");
                payload.put("userId", otherUserId);
                payload.put("online", true);

                String json = mapper.writeValueAsString(payload);
                synchronized (session) {
                    if (session.isOpen()) {
                        session.sendMessage(new TextMessage(json));
                    }
                }
            }
        }
    }



    //Kullanıcı çıkınca oturumu Map'ten siler.

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Long userId = extractUserId(session);
        userSessions.remove(userId);
        System.out.println("Kullanıcı bağlantıyı kapattı: " + userId);

      /*  User user = userRepository.findById(userId).orElseThrow();
        user.setOnline(false);
        userRepository.save(user);
        userRepository.flush(); //  bunu ekle, veritabanına anında yazılsın
*/
        userStatusService.markOffline(userId); //  işlem artık transactional ve dışarıda



        broadcastOnlineStatus(userId, false);
    }

    //Websocket bağlantısındaki userId'yi query'den alır.
    private Long extractUserId(WebSocketSession session) {
        // Bağlantı sırasında userId query parametre olarak gelmeli: ws://localhost:8080/ws/chat?userId=5

        //Kullancının websockete bağlanırken kullandığı Url i alır daha sonra biz onu string yaparız.
        String uri = session.getUri().toString();
        //bu satir stringi parçalar userId ye göre.
        //sonuç parts[0]-> "ws://localhost:8080/ws/chat?
        //parts[1]-> "7
        String[] parts = uri.split("userId=");
        //7 stringini long a çevirir.
        return Long.parseLong(parts[1]);
    }
}

