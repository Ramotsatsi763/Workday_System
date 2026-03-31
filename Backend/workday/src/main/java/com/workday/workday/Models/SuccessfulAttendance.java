package com.workday.workday.Models;

public class SuccessfulAttendance 
{
    private int status;
    private String message;
    private String event_type;

        public int getStatus() {return status;}
        public void setStatus(int status) {this.status = status;}
        
        public String getMessage() {return message;}
        public void setMessage(String message) {this.message = message;}
        
        public String getEvent_type() {return event_type;}
        public void setEvent_type(String event_type) {this.event_type = event_type;}
 
}
