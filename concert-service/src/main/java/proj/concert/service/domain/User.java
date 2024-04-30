package proj.concert.service.domain;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import javax.persistence.*;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "USERS")
public class User {
    @Id
    @Column(name = "ID")
    private Integer id;
    @Column(name = "USERNAME")
    private String username;
    @Column(name = "PASSWORD")
    private String password;

    @Version
    @Column(name = "VERSION")
    private Integer version;

    public User(Integer id, String username, String password){
        this.id = id;
        this.username = username;
        this.password = password;
    }

    public User(String username, String password) {
        this(null, username, password);
    }

    public User() {

    }

    public Integer getId() {
        return this.id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    public String toString() {
        StringBuffer buffer = new StringBuffer();
        buffer.append("User: id ");
        buffer.append(id);
        buffer.append(", username ");
        buffer.append(username);
        buffer.append(", password ");
        buffer.append(password);

        return buffer.toString();
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof User))
            return false;
        if (other == this)
            return true;

        User rhs = (User) other;
        return new EqualsBuilder().
                append(id, rhs.getId()).
                append(username, rhs.getUsername()).
                append(password, rhs.getPassword()).
                isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 31).
                append(getClass().getName()).
                append(id).
                append(username).
                append(password).
                toHashCode();
    }
}
