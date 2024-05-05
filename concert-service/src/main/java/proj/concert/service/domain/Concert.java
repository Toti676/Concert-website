//from the original project concert.java file

package proj.concert.service.domain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.*;

import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

// My added imports
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "CONCERTS")
public class Concert {

    @Id
    @Column(name = "ID")
    private Long id;
    @Column(name = "TITLE")
    private String title;
    @Column(name = "IMAGE_NAME")
    private String imgName;
    @Column(name = "BLURB", length = 2000)
    private String blurb;
    @ElementCollection
    @CollectionTable(name = "CONCERT_DATES", joinColumns = @JoinColumn(name = "CONCERT_ID"))
    @Column(name = "DATE")
    private Set<LocalDateTime> dates = new HashSet<>();
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "CONCERT_PERFORMER",
            joinColumns = @JoinColumn(name = "CONCERT_ID", referencedColumnName = "ID"),
            inverseJoinColumns = @JoinColumn(name = "PERFORMER_ID", referencedColumnName = "ID")
    )
    private List<Performer> performers = new ArrayList<>();

    @ManyToMany(mappedBy = "concerts")
    private Set<User> users = new HashSet<>();

    public Set<User> getUsers() {
        return users;
    }

    public void setUsers(Set<User> users) {
        this.users = users;
    }

    public void addUser(User user) {
        this.users.add(user);
        user.getConcerts().add(this);
    }

    public void removeUser(User user) {
        this.users.remove(user);
        user.getConcerts().remove(this);
    }
    public Concert() {
    }

    public Concert(Long id, String title, String imgName, String blurb) {
        this.id = id;
        this.title = title;
        this.imgName = imgName;
        this.blurb = blurb;
    }

    public Concert(String title, String imgName) {
        this.title = title;
        this.imgName = imgName;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getImageName() {
        return imgName;
    }

    public String getBlurb() {
        return blurb;
    }

    public Set<LocalDateTime> getDates() {
        return dates;
    }

    public List<Performer> getPerformers() {
        return performers;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setImageName(String imgName) {
        this.imgName = imgName;
    }

    public void setBlurb(String blurb) {
        this.blurb = blurb;
    }

    public void setDates(Set<LocalDateTime> dates) {
        this.dates = dates;
    }

    public void setPerformers(List<Performer> performers) {
        this.performers = performers;
    }

    public void addPerformer(Performer performer) {
        this.performers.add(performer);
    }

    public void addDates(LocalDateTime date) {
        this.dates.add(date);
    }

    @Override
    public String toString() {
        StringBuffer buffer = new StringBuffer();
        buffer.append("Concert: id ");
        buffer.append(id);
        buffer.append(", title ");
        buffer.append(title);
        buffer.append(", image name ");
        buffer.append(imgName);
        buffer.append(", blurb ");
        buffer.append(blurb);
        buffer.append(", dates ");
        buffer.append(dates);
        buffer.append(", performers ");
        buffer.append(performers);

        return buffer.toString();
    }

    // Override equals method to compare Concert objects
    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Concert))
            return false;
        if (other == this)
            return true;

        Concert rhs = (Concert) other;
        return new EqualsBuilder().
                append(id, rhs.getId()).
                append(title, rhs.getTitle()).
                isEquals();
    }

    // Override hashCode method to generate hash codes for Concert objects
    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 31).
                append(getClass().getName()).
                append(id).
                append(title).
                toHashCode();
    }
}
