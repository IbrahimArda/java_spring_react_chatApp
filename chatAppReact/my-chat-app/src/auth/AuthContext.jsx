import { createContext, useContext, useEffect, useState } from "react";


const AuthContext = createContext();

export const AuthProvider = ({children}) => {

const [isAuthenticated, setIsAuthenticated] = useState(false);

useEffect(() => {

    const token = localStorage.getItem("token")
    setIsAuthenticated(!!token);

}, [])

const login = (token, userId) => {
    localStorage.setItem("token", token);
    localStorage.setItem("userId", userId);
    setIsAuthenticated(true);
}

const logout = () => {
    localStorage.removeItem("token");
    setIsAuthenticated(false);
}


return(
    <AuthContext.Provider value={{isAuthenticated, login, logout}}>
        {children}
    </AuthContext.Provider>
)

};

export const useAuth = () => useContext(AuthContext); 


