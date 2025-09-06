package com.example.demo.Controller;

import com.example.demo.entities.Role;
import com.example.demo.entities.User;
import com.example.demo.repository.RoleRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.utilities.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/auth")
public class AuthController {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtUtil jwtUtil;
    private final  AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    public AuthController(UserRepository userRepository,RoleRepository roleRepository,JwtUtil jwtUtil,AuthenticationManager authenticationManager,PasswordEncoder passwordEncoder)
    {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtUtil = jwtUtil;
        this.authenticationManager = authenticationManager;
        this.passwordEncoder = passwordEncoder;
    }
    @PostMapping("/register")
    public String register(@RequestBody UserRegistrationClass userdata)
    {
            String username = userdata.getUsername();
            if(userRepository.existsByUsername(username))
            {
                return "Username already taken";
            }
            Set<Role> roles = new HashSet<Role>();
            List<String> roleNames = userdata.getRoles();
            for(String role:roleNames)
            {
                    Role rolename=roleRepository.findByName(role)
                            .orElseGet(()->roleRepository.save(new Role(role)));
                    roles.add(rolename);
            }
            String encodepassword = passwordEncoder.encode(userdata.getPassword());
            User newuser = new User();
            newuser.setRoles(roles);
            newuser.setPassword(encodepassword);
            newuser.setEmail(userdata.getEmail());
            newuser.setUsername(userdata.getUsername());
            userRepository.save(newuser);
            return "User registered successfully";
    }
    @PostMapping("/login")
    public String login(@RequestBody UserRegistrationClass userdata)
    {
        String username = userdata.getUsername();
        String password = userdata.getPassword();
        if(username.isEmpty() || password.isEmpty())
        {
            return "Missing fields";
        }
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username,password)
        );
        if(authentication.isAuthenticated())
        {
            return jwtUtil.generateToken(username);
        }else
        {
            return "Login is unsuccessfull";
        }
    }
    public static class UserRegistrationClass{
        private String username = "";
        private String email = "";
        private String password = "";
        private List<String> roles;

        public String getUsername()
        {
            return username;
        }
        public String getEmail()
        {
            return email;
        }
        public String getPassword()
        {
            return  password;
        }
        public List<String> getRoles()
        {
            return roles;
        }
        public void setUsername(String username)
        {
            this.username = username;
        }
        public void setEmail(String email)
        {
            this.email = email;
        }
        public void setPassword(String password)
        {
            this.password = password;
        }
        public void setRoles(List<String> roles)
        {
            this.roles = roles;
        }
    }
}
