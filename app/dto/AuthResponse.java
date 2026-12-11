package dto;

public class AuthResponse {
    private final String token;       // empty after signup, filled after login
    private final String username;
    private final String fullName;

    public AuthResponse(String token,String username, String fullName){
        this.token = token;
        this.username = username;
        this.fullName = fullName;
    }
    public String getToken(){
        return token;
    }
    public String getUsername(){
        return username;
    }
    public String getFullName(){
        return fullName;
    }
}
