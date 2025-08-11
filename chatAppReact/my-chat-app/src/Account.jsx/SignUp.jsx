import React, { useState } from 'react'
import { Link } from 'react-router-dom';
import './signup.css'
import AuthService from './AuthService';
import EmailVerificationPopup from './EmailVerificationPopup';

export default function SignUp() {

const [username, setUsername] = useState("");
const [password, setPassword] = useState("");
const [email, setEmail] = useState("");
const [showPopup, setShowPopup] = useState(false);

const  handleSubmit = async (e)=> {

  //formun tarayıcı tarafında varsayılan olarak gönderilmesini engeller. 
  //eğer bunu kullanmaz isek, form submit edildiğinde, sayfa otomatik olarak yenilenir. Bu da state lerin, API isteği göndermeden sayfanın sıfırlanmasına, react componentinin baştan render edilmesine neden olur.
    e.preventDefault();

    try {
      
       await AuthService.register({username, password, email});
      
    setShowPopup(true);


    } catch (error) {
      alert("kayıt başarısız" + error.response.data.message);
    }
 

}


  return (
    <div>
     <div className='div-signup'>
        <form className='form-signup' onSubmit={handleSubmit}>
         
         <h3 className='header-signup'>Sign-Up</h3>
         
         <label htmlFor="username">Username</label>
         <input type="text"
         id='username'
         placeholder='username'
         className='input'
         value={username}
         onChange={(e) => setUsername(e.target.value)}
          
         />

         <label htmlFor="password">Password</label>
         <input type="password" 
         id='password'
         placeholder='password'
         className='input'
         value={password}
         onChange={(e) => setPassword(e.target.value)}
         />

         <label htmlFor="email">Email</label>
         <input type="email" 
         id='email'
         placeholder='email'
         className='input'
         value={email}
         onChange={(e) => setEmail(e.target.value)}
         
         />

         <button className='button-signup' type='submit'>Sign-Up</button>
         <p className='login-link'>If u a member go to 
            <Link to= '/login'>Login Page</Link>
         </p>



        </form>

        {/* aşağıdaki ifade biraz js bilgisi gerektirmekte. jsx te aşağıdaki gibi js ifadelerini yazmak için
        {...} ifadesini kullanman gerekir. Bu ifade koşullu render işlemi. Aşağıdaki ifade js in kısa devre koşuludur. Eğer showPopup true ise sonraki component render edilir. Render edilen componente  zaten propslar ile veri aktarımı yapılmakta. eğer showPopup false ise çalışmaz ifade.
        */}

         {(showPopup && <EmailVerificationPopup email={email} onClose={()=> setShowPopup(false)}></EmailVerificationPopup>)}
        
     </div>



    </div>
  )
}
