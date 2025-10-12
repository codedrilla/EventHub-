package au.edu.rmit.sept.webapp.model;

import jakarta.validation.constraints.NotBlank;

public class UserDTO {
    @NotBlank
    private String firstname;
    @NotBlank
    private String lastname;
    @NotBlank
    private String email;
    @NotBlank
    private String password;

    private int type = 0;

    public int getType() {
        return type;
    }
    private int id = 0;

    public UserDTO() {
        
    }

    public UserDTO(int id, @NotBlank String firstname, @NotBlank String lastname, @NotBlank String email,
            @NotBlank String password, int type) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.password = password;
        this.id = id;
        this.type = type;
    }
    public int getId() {
        return id;
    }
    public String getFirstname() {
        return firstname;
    }
    public String getLastname() {
        return lastname;
    }
    public String getEmail() {
        return email;
    }
    public String getPassword() {
        return password;
    }
}
