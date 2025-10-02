package Model;

import java.util.ArrayList;

public class Site {
    private String siteId;
    private User owner;
    private int maxCapacity;
    private String name;
    private String imageUrl;
    private String description;
    private String address;
    private Double latitude;
    private Double longitude;
    private ArrayList<User> volunteer;

    public Site(String siteId, User owner, int maxCapacity, String name, String imageUrl, String description, String address, Double latitude, Double longitude, ArrayList<User> volunteer) {
        this.siteId = siteId;
        this.owner = owner;
        this.maxCapacity = maxCapacity;
        this.name = name;
        this.imageUrl = imageUrl;
        this.description = description;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.volunteer = volunteer;
    }

    public Site() {
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getSiteId() {
        return siteId;
    }

    public void setSiteId(String siteId) {
        this.siteId = siteId;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void setMaxCapacity(int maxCapacity) {
        this.maxCapacity = maxCapacity;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }


    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public ArrayList<User> getVolunteer() {
        return volunteer;
    }

    public void setVolunteer(ArrayList<User> volunteer) {
        this.volunteer = volunteer;
    }
}
