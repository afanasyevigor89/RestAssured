package core.dot;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreatedUser {
    private int id;
    private String name;
    private String email;
    private String gender;
    private String status;
}