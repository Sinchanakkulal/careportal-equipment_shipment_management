package services;

import javax.inject.Singleton;

import dto.AuthRequest;
import dto.AuthResponse;
import exceptions.DuplicateResourceException;
import exceptions.ValidationException;
import models.User;
import java.sql.Connection;
import java.sql.SQLException;

import javax.inject.Inject;
import repositories.UserRepository;
import org.mindrot.jbcrypt.BCrypt;


@Singleton
public class AuthService {
    private final Common common;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    @Inject
    public AuthService(Common common,UserRepository userRepository,JwtService jwtService){
        this.common = common;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    } 

    public AuthResponse signup(AuthRequest request) {
        String username = clean(request.getUsername()).toLowerCase();
        String fullName = clean(request.getFullName());
        String password = request.getPassword() == null ? "" : request.getPassword();

        if(!username.matches("[a-z0-9_.-]{3,50}")){
            throw new ValidationException("Username must be 3 to 50 characters: letters, digits, _ . or -");
        }

        if(fullName.isEmpty() || fullName.length() >= 100){
            throw new ValidationException("Full name is required (100 characters at most).");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setFullName(fullName);
        user.setPasswordHash(BCrypt.hashpw(password, BCrypt.gensalt(10))); 

        Connection connect = null;
        try{
            connect = common.openConnection();
            if(userRepository.findByUsername(connect,username).isPresent()){
                throw new DuplicateResourceException("Username already exists");
            }
            userRepository.insert(connect, user);
            return new AuthResponse(null,username,fullName);
        }catch (SQLException e){
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }finally{
            common.closeConnection(connect);
        }
    }

    public AuthResponse login(AuthRequest request){
        String username = clean(request.getUsername()).toLowerCase();
        String password = clean(request.getPassword() == null ? "" : request.getPassword());


        Connection connect = null;
        try{
            connect = common.openConnection();
            
            User user = userRepository.findByUsername(connect, username).orElse(null);

            if(user == null || !user.isActive() || !BCrypt.checkpw(password, user.getPasswordHash())){
                return null;
            }
            String token = jwtService.createToken(user);
            return new AuthResponse(token,user.getUsername(),user.getFullName());
        }catch (SQLException e){
            throw new RuntimeException("Database error: " + e.getMessage(), e);
        }finally{
            common.closeConnection(connect);
        }
    }

    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }
}
