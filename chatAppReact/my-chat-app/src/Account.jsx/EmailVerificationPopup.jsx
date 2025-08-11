import React, { useState } from 'react'
import AuthService from './AuthService';
import './verify.css';

//email ve onClose propslarını neden kullandık? 
//bu email verisi bize signup componentinden gelid bu function bunu bilemez.Kendisine gönderilmesi lazım.
//bu component kendi kendine kapanamaz. Kendisini gösteren bir üst component, yani signup popup'ı açtığı gibi kapatır da.  
export default function EmailVerificationPopup({email, onClose}) {
 
    const [code, setCode] = useState("");
    const [message, setMessage] = useState("");


    const handleVerify = async ()=> {
       
        try {
            
            const res = await AuthService.verifyEmail(email, code);
            setMessage("Doğrulama başarılı");
            setTimeout(()=> {
                onClose(); // popup ı kapatmak için.

            }, 1000);

        } catch (error) {
            
            setMessage("Doğrulama başarısız ya da süresi dolmuş!");
        }

    }

 
    return (

    <div className='popup-div'>
        <div className='popup-content'>
            <h3>Email Doğrulama</h3>
            <p>{email} adresine gelen kodu giriniz!</p>
            <input type="text"
            value={code}
            onChange={(e) => setCode(e.target.value)}
            placeholder='kod'
            />
            <button onClick={handleVerify}>Doğrula</button>
            {message && <p>{message}</p>}
            <button onClick={onClose}>Kapat</button>
        </div>


    </div>
  )
}
