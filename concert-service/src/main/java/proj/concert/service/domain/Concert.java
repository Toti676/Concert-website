package proj.concert.service.domain;

import proj.concert.common.dto.PerformerDTO;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

public class Concert {

    private Long id;
    private String title;
    private String imgName;
    private String blurb;
    private Set<LocalDateTime> dates = new HashSet<>();
    private List<Performer> performers = new ArrayList<>();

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
}
