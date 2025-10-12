package au.edu.rmit.sept.webapp.model;

public class UserResponseDTO {
    private int id;
    private String email;
    private String firstName;
    private String lastName;
    private int type;

    public UserResponseDTO(int id, String email, String firstName, String lastName, int type) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.type = type;
    }

    public UserResponseDTO() {
        
    }
    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public int getType() { return type; }
}
