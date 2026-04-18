package com.example.demo.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dto.UserDTO;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepo;
import com.example.demo.service.UserService;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@Slf4j
// @NoArgsConstructor không cần thiết
@AllArgsConstructor
// nếu tao có field và nó là final, đồng thời cũng là bean, thêm nữa tao có hàm
// dựng, thì ioc tự động tiêm bean vào Controller của tao à
@RequestMapping("/admin/users")
public class AdminController {
    private final UserService userService; // nhớ phải có final để Spring nó tự tiêm
    private final UserRepo userRepo;

    @GetMapping("/show-list-user")
    public String userList(
            Model model,
            @RequestParam(defaultValue = "0") int pageNumber, // tại sao phải gán default như vậy
            // vì nếu fe quên không truyền defaul thì Spring sẽ tự động gán null, mà int
            // không chứa null, lỗi ngay
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(pageNumber, size); // dùng phương thức tĩnh của lớp PageRequest
        List<User> list = userService.listUsers(pageable);
        model.addAttribute("list", list);
        model.addAttribute("pageNumber", pageNumber); // Gửi lại để HTML biết đang ở đâu
        model.addAttribute("size", size); // Gửi lại để giữ nguyên kích thước trang
        return "admin/user/user-list";

        // pageNumber=0&size=10 Nó là Query Parameters. Đây không phải là Request POST.
        // Trong các hệ thống lấy dữ liệu (Read), người ta dùng GET.
    }

    @PostMapping("/create-user")
    public String createUser(
            @Valid @ModelAttribute("newUser") UserDTO.Create userDto,
            BindingResult result) {
        // model.addAttribute(fullName, fullName);
        // model.addAttribute(password, password);
        // model.addAttribute(email, email);
        if (result.hasErrors()) {
            return "redirect:create-user";
        }
        userService.save(userDto.toEntity());
        return "redirect:show-list-user";
    }

    @GetMapping("/create-user")
    public String showForm(Model model) {
        model.addAttribute("newUser", new UserDTO.Create()); // Phải có dòng này để Thymeleaf không bị lỗi 'newUser' is
                                                             // // null
        return "admin/user/create-user";
    }

    @PostMapping("/upload/images/{id}")
    public String hanldeUploadImage(@PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes ra) throws IOException { // 
        userService.saveImage(file, id);
        ra.addAttribute("message", "success");
        return "redirect:/admin/users/show-list-user";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id, String fullName, String address) {
        UserDTO.Update update = new UserDTO.Update(fullName, address);
        userService.editUser(id, update);
        return "redirect:/admin/users/show-list-user";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Model model) {
        User user = userRepo.findById(id).orElseThrow(() -> new RuntimeException("Khong tim thay user nay" + id));
        UserDTO.Response response = UserDTO.Response.from(user);
        model.addAttribute("user", response);
        return "admin/user/edit-user";
    }

    // @GetMapping("/upload/images/{id}") thừa
    // public String hanldeUploadImage(@PathVariable Long id, Model model) {
    //     return "admin/user/edit-user";
    // }
    
}   
