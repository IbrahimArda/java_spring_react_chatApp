
import axios from "axios";

const API = "http://localhost:8080"


//user kullanma sebebimiz, frontend den backend e gönderdiğimiz kayıt bilgilerini(payload) temsil eder.
// adrese user nesnesini json formatında gönder dedim aslında. User signup taki inputları temsil ediyor.
const register = (user) => axios.post(`${API}/user/create`, user);


const verifyEmail = (email, code) => axios.post(`${API}/verify/email`, {email, code});

const login = (email, password) => axios.post(`${API}/auth/login`, {email, password});



//Bu kodda neden Bearer<Token> header'ın eklenme sebebi, Bu endpoint public değil AuthenticationPrincipal veya 
//.authenticated() gibi koruma altında olan endpoint'lere yöneliktir. Token'ı taşıyan client(frontend), bu header
//ile kendini tanıtır.
const currentUser = () => axios.get(`${API}/user/me`, {

  headers: {
    Authorization: `Bearer ${localStorage.getItem("token")}`
  }

});  

const allUsers = () => axios.get(`${API}/user/all`,{
  
  headers: {
    Authorization: `Bearer ${localStorage.getItem("token")}`
  }
});

const getMessagesBetween = (user1Id, user2Id) => axios.get(`${API}/message/users/${user1Id}/${user2Id}`, {
  headers: {
  Authorization: `Bearer ${localStorage.getItem("token")}`
  }
});

const markAsMessageAsSeen = (messageId) => {
  return axios.put(`${API}/message/${messageId}/seen`, {}, {
    headers: {
      Authorization: `Bearer ${localStorage.getItem("token")}`
    }
  });
};

export default {

  register, 
  verifyEmail,
  login,
  currentUser,
  allUsers,
  getMessagesBetween,
  markAsMessageAsSeen
};
