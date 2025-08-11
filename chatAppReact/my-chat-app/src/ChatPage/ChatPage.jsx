import React, { use, useEffect, useState, useRef } from 'react';
import AuthService from '../Account.jsx/AuthService';
import { fromJSON } from 'postcss';
import { data } from 'react-router-dom';
import { useAuth } from "../auth/AuthContext";
import { useNavigate } from "react-router-dom";

// ChatPage bileşeni dışa aktarılıyor
export default function ChatPage() {

    // Gerekli state değişkenleri tanımlanıyor
    const [user, setUser] = useState([]); // Tüm kullanıcıları tutar
    const [selectedUser, setSelectedUser] = useState(null); // Seçilen kullanıcıyı tutar (mesajlaşmak için)
    const [message, setMessage] = useState([]); // Mesaj listesini tutar
    const [inputText, setInputText] = useState(""); // Mesaj giriş kutusundaki metni tutar
    const [socket, setSocket] = useState(null); // WebSocket bağlantısını tutar (şu an aslında kullanılmıyor, socketRef kullanılıyor)
    const [isUserListLoaded, setIsUserListLoaded] = useState(false); // Kullanıcı listesi yüklendi mi kontrolü

    // navigate fonksiyonu ile yönlendirme yapılabilir
    const navigate = useNavigate();

    // Özel bir auth hook kullanılarak logout fonksiyonu alınır
    const { logout } = useAuth();

    // LocalStorage'dan mevcut kullanıcı ID'si alınır ve Number'a çevrilir
    const currentUserId = Number(localStorage.getItem("userId"));

    // WebSocket bağlantısı için referans (useRef kullanılır çünkü bu değer değişse bile bileşen yeniden render edilmez)
    const socketRef = useRef(null);

    // Zaman damgasını okunabilir saat formatına çevirir
    const formatTimestamp = (isoTime) => {
        const date = new Date(isoTime);
        return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
    };

    // Bileşen ilk yüklendiğinde tüm kullanıcılar çekilir
    useEffect(() => {
        const fetchUser = async () => {
            try {
                const res = await AuthService.allUsers(); // API'den kullanıcıları getir
                setUser(res.data.data); // Kullanıcıları state'e kaydet
                setIsUserListLoaded(true); // Liste yüklendi olarak işaretle
            } catch (error) {
                console.error("Kullanıcılar bulunamadı!", error); // Hata varsa yazdır
            }
        };

        fetchUser(); // Fonksiyon çağrılır
    }, []); // Sadece bir kez çalışır (componentDidMount gibi)

    // WebSocket bağlantısı kullanıcı ID ve kullanıcı listesi yüklendikten sonra kurulacak
    useEffect(() => {
        // Eğer userId yoksa ya da liste yüklenmediyse ya da socket zaten açıksa çık
        if (!currentUserId || !isUserListLoaded || socketRef.current) return;

        // WebSocket bağlantısı oluşturuluyor
        const ws = new WebSocket(`ws://localhost:8080/ws/chat?userId=${currentUserId}`);
        socketRef.current = ws;

        // WebSocket bağlantısı açıldığında
        ws.onopen = () => {
            console.log('✅ WebSocket bağlantısı açıldı. UserID:', currentUserId);
        };

        // Sunucudan gelen WebSocket mesajı
        ws.onmessage = (event) => {
            const data = JSON.parse(event.data); // JSON parse edilir
            console.log('📩 Gelen WS mesajı: ', data);

            if (data.type === 'status') {
                // Kullanıcının çevrim içi durumu güncelleniyor
                setUser((prev) =>
                    prev.map((u) =>
                        u.id === data.userId ? { ...u, online: data.online } : u
                    )
                );
            } else {
                // Yeni mesaj state'e ekleniyor
                setMessage((prev) => [...prev, data]);
            }
        };

        // WebSocket bağlantısı kapandığında
        ws.onclose = () => {
            console.log('❌ WebSocket bağlantısı kapandı.');
        };

        // Cleanup: Bileşen unmount olursa WebSocket kapatılır
        return () => {
            ws.close();
            socketRef.current = null;
        };
    }, [currentUserId, isUserListLoaded]); // Bu effect sadece ID ve liste yüklendiğinde çalışır

    // Çıkış yapma fonksiyonu
    const handleLogout = () => {
        // WebSocket bağlantısı varsa kapat
        if (socketRef.current && socketRef.current.readyState === WebSocket.OPEN) {
            socketRef.current.close();
            socketRef.current = null;
        }
        logout(); // Auth sisteminden çıkış
        navigate("/login"); // Giriş ekranına yönlendirme
    }

    // Seçilen kullanıcı değiştiğinde, o kullanıcıyla olan mesajlar getiriliyor
    useEffect(() => {
        const fetchMessage = async () => {
            // Eğer kullanıcı seçilmemişse çık
            if (!selectedUser?.id || !currentUserId) return;

            try {
                const res = await AuthService.getMessagesBetween(currentUserId, selectedUser.id);
                console.log("mesajlar: ", res.data.data);
                setMessage(res.data.data); // Mesajları state'e ekle
            } catch (error) {
                console.error("mesajlar gelmedi!", error);
            }
        };

        fetchMessage(); // fonksiyon çağrılır
    }, [selectedUser]); // selectedUser değiştiğinde çalışır

    // Mesaj gönderme fonksiyonu
    const handleSend = () => {
        // Kullanıcı seçilmemişse veya mesaj boşsa gönderme
        if (!selectedUser || inputText.trim() === "") {
            console.warn("⚠️ Mesaj gönderilemedi: Kullanıcı seçilmemiş veya mesaj boş.");
            return;
        }

        // Yeni mesaj nesnesi oluşturuluyor
        const newMessage = {
            from: currentUserId,
            to: selectedUser.id,
            text: inputText.trim(),
            timeStamp: new Date().toISOString(),
        };

        console.log("✉️ Yeni mesaj oluşturuldu:", newMessage);

        // WebSocket bağlantısı açık mı kontrol edilir
        if (socketRef.current && socketRef.current.readyState === WebSocket.OPEN) {
            console.log("✅ WebSocket bağlantısı açık. Mesaj gönderiliyor...");
            socketRef.current.send(JSON.stringify(newMessage)); // Mesaj gönderilir
        } else {
            console.error("❌ WebSocket bağlantısı KAPALI. Mesaj gönderilemedi!");
        }

        // Yeni mesaj local olarak state'e eklenir
        console.log("📝 Mesaj state'e ekleniyor...");
        setMessage((prev) => [...prev, newMessage]);

        // Mesaj kutusu temizlenir
        setInputText("");
    };

    // Mesajın görüldü olarak işaretlenmesi (backend'e bildirme ve local state güncelleme)
    const handleSeen = async (msgId) => {
        console.log("Görüldü gönderilen mesaj ID:", msgId);

        try {
            await AuthService.markAsMessageAsSeen(msgId); // API'ye mesaj görüldü bildirimi

            // Local state içinde görüldü durumu güncellenir
            setMessage((prev) =>
                prev.map((msg) =>
                    Number(msg.id) === Number(msgId) ? { ...msg, seen: true } : msg
                )
            );

            // WebSocket ile karşı tarafa da bildir
            if (socket && socket.readyState === WebSocket.OPEN) {
                socket.send(
                    JSON.stringify({
                        type: "seen",
                        messageId: msgId,
                        from: currentUserId,
                        to: selectedUser.id,
                    })
                );
            }
        } catch (error) {
            console.error("Mesaj görüldü!!", error);
        }
    };







  return (
    <div className="flex h-screen">
      {/* Kullanıcı Listesi */}
      <div className="w-1/4 bg-gray-100 p-4 border-r overflow-y-auto">
        <h2 className="text-xl font-bold mb-4">Kullanıcılar</h2>
        <ul>
            {user.map((user) => (

                <li
                
                key={user.id}
                className='mb-2 cursor-pointer hover:bg-gray-200 p-2 rounded'
                onClick={() => {
                    console.log("secilen kullancı", user)    
                    setSelectedUser(user)}
                }
                    >

                 {user.username}
                 

        <span
        className={`ml-2 inline-block w-3 h-3 rounded-full ${
          user.online ? 'bg-green-500' : 'bg-gray-400'
        }`}>
        </span>

                </li>
            ))}
          
        </ul>
      </div>

      {/* Chat Alanı */}
      <div className="flex-1 flex flex-col">
        {/* Üst Bar */}
        <div className="bg-white border-b p-4 font-semibold text-lg flex justify-between items-center">
  <div>
    {selectedUser
      ? `${selectedUser.username} (${selectedUser.id}) ile sohbet`
      : "RafaApp"}
  </div>

  <button
    onClick={handleLogout}
    className="text-sm bg-red-500 hover:bg-red-600 text-white px-3 py-1 rounded"
  >
    Logout
  </button>
</div>


        {/* Mesaj Geçmişi */}
        <div className="flex-1 p-4 overflow-y-auto bg-gray-50">
          {message
  .filter(msg =>
    (Number(msg.to) === Number(selectedUser?.id) && Number(msg.from) === Number(currentUserId)) ||
    (Number(msg.from) === Number(selectedUser?.id) && Number(msg.to) === Number(currentUserId))
  )
  .map((msg, index) => (
    <div
     key={index}
    onMouseEnter={() => {
        console.log("mesaj objesi: ", msg);
        if(msg.from !== currentUserId && !msg.seen){
          handleSeen(msg.id)
        }
        }}
    className={`mb-5 ${msg.from == currentUserId ? "text-right" : "text-left"}`}>
    
      <div className={`inline-block p-2 rounded shadow max-w-xs ${
  msg.from === currentUserId ? 'bg-blue-100' : 'bg-white'
}`}>
  <div>{msg.text}</div>

  <div className="text-xs text-gray-500 mt-1 text-right">
    {formatTimestamp(msg.timeStamp)}
  </div>

  {Number(msg.from) === Number(currentUserId) && msg.seen && (
    <div className="text-xs text-gray-400 text-right">✓✓</div>
  )}
</div>

    </div>
))}

        </div>

        {/* Mesaj Giriş Alanı */}
        <div className="p-4 border-t flex">
          <input
            type="text"
            value={inputText}
            onChange={(e) => setInputText(e.target.value)}
            placeholder="Mesaj yaz..."
            className="flex-1 border rounded px-4 py-2 mr-2"
          />
          <button 
          onClick={handleSend}
          className="bg-blue-500 text-white px-4 py-2 rounded hover:bg-blue-600">
            Gönder
          </button>
        </div>
      </div>
    </div>
  );
}



