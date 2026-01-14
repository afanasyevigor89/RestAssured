package core.dot;

import lombok.*;

@Getter
@Setter
public class NewUser {
    private String email;
    private String name;
    private String gender;
    private String status;

    private NewUser(Builder builder) {
        this.email = builder.email;
        this.name = builder.name;
        this.gender = builder.gender;
        this.status = builder.status;
    }

    public static class Builder {
        private String email;
        private String name;
        private String gender;
        private String status;

        public Builder() {}

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder gender(String gender) {
            this.gender = gender;
            return this;
        }

        public Builder status(String status) {
            this.status = status;
            return this;
        }

        public NewUser build() {
            return new NewUser(this);
        }
    }
}