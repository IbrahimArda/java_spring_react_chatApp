import React from 'react'
import { Navigate } from 'react-router-dom';

// buradaki children, <ProtectedRoute>...</ProtectedRoute> içinde yerleştirilen bileşeni temsil eder. Eğer token varsa o bileşeni örneğin <Home/> ekrana döndürürüz. Yoksa logine yönlendiririz.
const ProtectedRoute = ({children}) => {

    const token = localStorage.getItem("token");


    if(!token){
        return <Navigate to= "/login" />

    }

  
  
    return children;
    

}

export default ProtectedRoute;
