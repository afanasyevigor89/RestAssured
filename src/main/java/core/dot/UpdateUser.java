package core.dot;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUser {
    public String email;
    public String status;

    private UpdateUser(UpdateUser.Builder builder) {
        this.email = builder.email;
        this.status = builder.status;
    }

    public static class Builder {
        private String email;
        private String status;

        public Builder() {}

        public UpdateUser.Builder email(String email) {
            this.email = email;
            return this;
        }

        public UpdateUser.Builder status(String status) {
            this.status = status;
            return this;
        }

        public UpdateUser build() {
            return new UpdateUser(this);
        }
    }
}
