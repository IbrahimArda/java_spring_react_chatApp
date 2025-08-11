package com.ibardo77.chatApp.security.user;

import com.ibardo77.chatApp.model.User;
import com.ibardo77.chatApp.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class ChatUserDetailsService implements UserDetailsService {

    private UserRepository userRepository;

    public ChatUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
User user = (userRepository.findByEmail(email))
        .orElseThrow(() -> new UsernameNotFoundException("user not found"));

return ChatUserDetails.buildUserDetails(user);

    }
}
