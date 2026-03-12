package org.example.dtoproject.controller;

import org.example.dtoproject.DTO.userDTO;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(path="/users")
public class userController {
    @GetMapping
    public String message(){
        return "Hello, It's me Sanjeet, the default user";
    }
    @GetMapping("/{name}")
    public String getUserName(@PathVariable String name){
        return "Your name is "+name;
    }

    @GetMapping(path="/defaultUser")
    public userDTO userInfo(){
        return new userDTO(1, "Sanjeet Sahu", "ECE", 60, true);
    }

    @GetMapping(path="/customUserInfo")
    public String getCustomUserInfo(@RequestParam(required = false) String name,
                                    @RequestParam(required = false) String batch){
        if(name!=null && batch!=null){
            return "Your name is "+name+"\nYour branch is "+batch;
        }else if(name!=null){
            return "Your name is "+name;
        }else if(batch!=null){
            return "Your branch is "+batch;
        }
        else return "Nothing";
    }
}
