package org.example.dtoproject.DTO;

public class userDTO {
    private Integer id;
    private String name;
    private String Batch;
    private Integer rollNo;
    private boolean isActive;
    public userDTO(){};

    public userDTO(Integer id, String name, String Batch, Integer rollNo, boolean isActive){
        this.id = id;
        this.name = name;
        this.Batch = Batch;
        this.rollNo = rollNo;
        this.isActive = isActive;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBatch() {
        return Batch;
    }

    public void setBatch(String batch) {
        Batch = batch;
    }

    public Integer getRollNo() {
        return rollNo;
    }

    public void setRollNo(Integer rollNo) {
        this.rollNo = rollNo;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }




}
