import React, { useEffect, useState } from 'react'
import Logout from '../Account.jsx/Logout'
import AuthService from '../Account.jsx/AuthService';

export default function Home() {
  
  const [username, setUsername] = useState("");

  useEffect(() => {


    const fetchUser = async () => {

      try {
        
        const res = await AuthService.currentUser();
        setUsername(res.data.data.username);

      } catch (error) {
        
        console.error("Kullanıcı bilgisi alınamadı.", error);
      }

    }


fetchUser();

  }, [])

  
  
  return (
   
    <>
   <div>Hoş geldin {username}!</div>
    <Logout/>
    </>
  )
}
