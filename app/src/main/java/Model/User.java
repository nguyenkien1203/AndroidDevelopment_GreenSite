package Model;

import java.util.ArrayList;

public class User {
    private String gmail;
    private String password;
    private String userId;
    private String name;
    private String imageUrl;
    private Double latitude;
    private Double longitude;
    private String address;
    private Site ownSite;
    private ArrayList<Site> volunteerSite;
    private ArrayList<Report> reports;
    private ArrayList<Notification> notifications;

    public User(String gmail, String password, String userId, String name, String imageUrl, Double latitude, Double longitude, String address, Site ownSite, ArrayList<Site> volunteerSite, ArrayList<Report> reports, ArrayList<Notification> notifications) {
        this.gmail = gmail;
        this.password = password;
        this.userId = userId;
        this.name = name;
        this.imageUrl = imageUrl;
        this.latitude = latitude;
        this.longitude = longitude;
        this.address = address;
        this.ownSite = ownSite;
        this.volunteerSite = volunteerSite;
        this.reports = reports;
        this.notifications = notifications;
    }

    public User() {
    }

    public ArrayList<Notification> getNotifications() {
        return notifications;
    }

    public void setNotifications(ArrayList<Notification> notifications) {
        this.notifications = notifications;
    }

    public ArrayList<Report> getReports() {
        return reports;
    }

    public void setReports(ArrayList<Report> reports) {
        this.reports = reports;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getGmail() {
        return gmail;
    }

    public void setGmail(String gmail) {
        this.gmail = gmail;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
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

    public Site getOwnSite() {
        return ownSite;
    }

    public void setOwnSite(Site ownSite) {
        this.ownSite = ownSite;
    }

    public ArrayList<Site> getVolunteerSite() {
        return volunteerSite;
    }

    public void setVolunteerSite(ArrayList<Site> volunteerSite) {
        this.volunteerSite = volunteerSite;
    }
}
