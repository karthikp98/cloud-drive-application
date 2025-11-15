package com.clouddrive.app.serivce;

import com.clouddrive.app.model.User;
import com.clouddrive.app.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String userName) throws UsernameNotFoundException {
        System.out.println("inside custom user service: "+userName);
        Optional<User> user = userRepository.findByUserName(userName);

        if(user.isEmpty()){
            System.out.println("user is empty ");
            throw new UsernameNotFoundException(userName);
        }
        System.out.println("inside custom user service user is: "+user.get().toString());
        return org.springframework.security.core.userdetails.User.builder()
                .username(user.get().getUserName())
                .password(user.get().getPassword())
                .roles("USER")
                .build();
    }


}
