package com.blog.authapp.Controller;

import com.blog.authapp.Dtos.UserDto;
import com.blog.authapp.Entity.User;
import com.blog.authapp.Services.UserService;
import com.blog.authapp.repositories.UserRepo;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/api/user")
@AllArgsConstructor
public class UserController {

    @Autowired
    private UserService userService;
    @PostMapping
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto)
    {
   return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(userDto));
    }

    @GetMapping
    public ResponseEntity<Iterable> getAllUsers()
    {
        return ResponseEntity.status(HttpStatus.OK).body(userService.getAllUsers());
    }

    @GetMapping("/email/{email}")
      public ResponseEntity<UserDto> getUserByEmail(@PathVariable String email)
      {
        return ResponseEntity.status(HttpStatus.OK).body(userService.getUserByEmail(email));
      }

      @GetMapping("/get/{id}")
      public ResponseEntity<UserDto> getUserById(@PathVariable String id)
      {
          return ResponseEntity.status(HttpStatus.OK).body(userService.getUserById(id));

      }
      @DeleteMapping("/delete/{id}")
    public void deleteUser(@PathVariable String id)
    {
        userService.deleteUser(id);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<UserDto> updateUser(@PathVariable String id, @RequestBody UserDto userDto)

    {
        return ResponseEntity.status(HttpStatus.OK).body(userService.updateUser(userDto,id));

    }
}
