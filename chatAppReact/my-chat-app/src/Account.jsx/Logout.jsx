import React from 'react'
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

const  Logout = () =>  {
  
    const navigate = useNavigate();
    const {logout} = useAuth();

  const handleLogout = () => {

    logout();
    navigate("/login");
  }
  
    return (
    <div>
        <button onClick={handleLogout}>Logout</button>
    </div>
  )
}

export default Logout;