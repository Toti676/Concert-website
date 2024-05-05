package proj.concert.service.domain;

import proj.concert.common.types.Genre;

import javax.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "PERFORMERS")
public class Performer {
    @Id
    @Column(name = "ID")
    private Long id;
    @Column(name = "NAME")
    private String name;
    @Column(name = "IMAGE_NAME")
    private String imgName;

    @Enumerated(EnumType.STRING)
    @Column(name = "GENRE")
    private Genre genre;
    @Column(name = "BLURB", length = 2000)
    private String blurb;
    public Performer(Long id, String name, String imgName, Genre genre, String blurb) {
        this.id = id;
        this.name = name;
        this.imgName = imgName;
        this.genre = genre;
        this.blurb = blurb;
    }

    public Performer(String name, String imgName, Genre genre, String blurb) {
        this.name = name;
        this.imgName = imgName;
        this.genre = genre;
        this.blurb = blurb;
    }

    public Performer() {
    }


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getImageName() {
        return imgName;
    }

    public Genre getGenre() {
        return genre;
    }

    public String getBlurb() {
        return blurb;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setImageName(String imgName) {
        this.imgName = imgName;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    public void setBlurb(String blurb) {
        this.blurb = blurb;
    }

    // Override toString method to provide string representation of Performer
    @Override
    public String toString() {
        StringBuffer buffer = new StringBuffer();
        buffer.append("Performer: id ");
        buffer.append(id);
        buffer.append(", name ");
        buffer.append(name);
        buffer.append(", imgName ");
        buffer.append(imgName);
        buffer.append(", genre ");
        buffer.append(genre);
        buffer.append(", blurb");
        buffer.append(blurb);


        return buffer.toString();
    }

    // Override equals method to compare Performer objects
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Performer performer = (Performer) o;
        return Objects.equals(id, performer.id);
    }

    // Override hashCode method to generate hash codes for Performer objects
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
