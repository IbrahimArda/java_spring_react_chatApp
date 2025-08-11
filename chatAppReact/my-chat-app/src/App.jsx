import { BrowserRouter as Router, Route, Routes } from 'react-router-dom'
import Login from './Account.jsx/Login'
import SignUp from './Account.jsx/SignUp'
import './App.css'
import Home from './ChatPage/Home'
import ProtectedRoute from './ProtectedPage/ProtectedRoute'
import {AuthProvider} from './auth/AuthContext.jsx';
import ChatPage from './ChatPage/ChatPage.jsx'

function App() {

  return (
    <AuthProvider>
  <Router>
    <Routes>
     <Route path='/login' element={<Login/> }/>
     <Route path='/signup' element={<SignUp/>}/>
     <Route path='/home' element={<ProtectedRoute><ChatPage/></ProtectedRoute>}/>
     </Routes>
    </Router>
    </AuthProvider>
  )
}

export default App
