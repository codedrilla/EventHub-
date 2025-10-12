package au.edu.rmit.sept.webapp.model;
import java.util.List;
public class AdminUserReponseDTO {
    private List<UserDTO> users;
    public AdminUserReponseDTO (List<UserDTO> users) {
        this.users = users;
    }
    public List<UserDTO> getUsers() {
        return users;
    }
}
