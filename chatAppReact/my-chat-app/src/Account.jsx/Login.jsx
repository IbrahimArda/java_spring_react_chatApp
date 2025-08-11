import React, { useState } from 'react'
import {Link, useNavigate} from 'react-router-dom';
import './login.css';
import AuthService from './AuthService';
import { useAuth } from '../auth/AuthContext';

 const Login = () => {

    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const navigate = useNavigate();
    const {login} = useAuth();

    const handleSubmit = async (e) => {
            
        e.preventDefault();
try {

    const response = await AuthService.login(email, password);
    const token = response.data.data.token;
    const userId = response.data.data.id;
    login(token, userId); //context üzerinden login işlemi(localstorage + useState)
      
    console.log(response.data);

    navigate("/home");

    
} catch (error) {

    alert("Giriş başarısız!!!" + error.response?.data?.message || error.message);
    
}

    };




  return (


    <div>
        <div className='div-login'>
            <form className='login-card' onSubmit={handleSubmit}>
            <h3 className='login-header'>Login</h3>
            
            <label htmlFor="email">Email</label>
            <input type="email"
            id='email'
            placeholder='email'
            className='input'
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            />

            <label htmlFor="password">Password</label>
            <input type="password"
            id='password'
            placeholder='password'
            className='input'
            value={password}
            onChange={(e) => setPassword(e.target.value)}

            />

<button className='login-button' type='submit'  >Login</button>
<p className='sign-up-link'>Are u not a member!
    <Link to='/signup'>Sign-Up</Link>
</p>
            </form>
        </div>
        
        
        
        </div>
  )


}
export default Login;