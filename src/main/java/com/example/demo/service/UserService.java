package com.example.demo.service;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.dto.UserDTO;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepo;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
// @NoArgsConstructor
@RequiredArgsConstructor // Thay @AllArgsConstructor bằng cái này để chỉ tiêm các field 'final'
@Slf4j
public class UserService {
    private final UserRepo userRepo; // để tiêm, tránh tạo ra 100 object, tốn bộ nhớ
    @Value("${upload.path}")
    private String uploadPath; // Sẽ lấy giá trị file:/E:/LaptopShopJavaSpring/uploads/

    public User save(User user) {
        log.info("Preparing save user {}", user.getFullName());
        return userRepo.save(user);
    }

    public void deleteUserById(Long id) {
        if (userRepo.existsById(id)) {
            userRepo.deleteById(id);
            log.info("success");
        } else {
            log.info("This id:{} doesn't exist!", id);
        }
    }

    public List<User> listUsers(Pageable pageable) {
        return userRepo.findAll(pageable).getContent();
    }

    // Mặc định, nếu bạn dùng JpaRepository, hàm findAll(Pageable pageable) trả về
    // một đối tượng Page<T>,
    // chứ không phải List<T>

    public String loadImage(MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IOException("Null file");
        }

        UUID uuid = UUID.randomUUID();
        String originalFileName = file.getOriginalFilename();
        String extension = ".jpg"; // Mặc định, còn png, webb nữa
        if (originalFileName != null && originalFileName.contains(".")) {
            extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        } else {
            throw new IllegalArgumentException("Invalid file, we only accept .jpg");
        }

        String fileName = uuid.toString() + extension;
        String cleanPath = uploadPath.replace("file:/", "");
        String targetPath = cleanPath + fileName;
        File folder = new File(cleanPath);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String dbPath = "/images/" + fileName; // để lưu vào db

        // try () Try-with-resources Java sẽ tự động đóng tài nguyên ngay khi khối lệnh
        // try kết thúc (dù có xảy ra lỗi hay không). khối lệnh try kết thúc chứ không
        // phải là đi ra khỏi try() là end
        // tránh lỗi memory leak
        try (InputStream is = file.getInputStream();
                BufferedInputStream bis = new BufferedInputStream(is);
                FileOutputStream fos = new FileOutputStream(targetPath);
                BufferedOutputStream bos = new BufferedOutputStream(fos)) {
            byte[] buffer = new byte[1024]; // Đọc mỗi lần 1KB
            int bytesRead;

            while ((bytesRead = bis.read(buffer)) != -1) { // load từng 1 kb lên một cho đến hết
                // Ở đây bạn có dữ liệu nhị phân (0-255) trong mảng buffer
                // Bạn có thể:
                // - Ghi vào một file khác (File ẩn/vĩnh viễn)
                // - Đẩy lên Cloud (S3, Cloudinary)
                // - Hoặc xử lý dữ liệu ảnh trực tiếp
                bos.write(buffer, 0, bytesRead);
            }
            bos.flush(); // nếu file chỉ có 2kb thì đổ luôn xuống đĩa đi, đừng đợt đến 8KB mới đổ
            // thực ra trong bos.close() của try() nó đã có sẵn flush rồi
        } catch (IOException e) {
            System.out.println("Error" + e.getMessage());
        }

        return dbPath;
    }

    @Transactional // chỉ có tác dụng với db, không có tác dụng với các thao tác với OS
    public void saveImage(MultipartFile file, Long userId) throws IOException {
        // String dbPath = loadImage(file); nên đẩy xuống, nhỡ đâu userID fail thì sao
        // nguyên tắc fail fast
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User với ID: " + userId));
        String dbPath = loadImage(file);
        try {
            user.setAvatar(dbPath);
            userRepo.save(user);
        } catch (Exception e) {
            // Nếu lưu DB lỗi, ta xóa file vừa mới lưu để sạch máy chủ
            // thêm hàm xóa ở đây
            throw e;
        }
    }

    @Transactional
    public void editUser(Long userId, UserDTO.Update userDTOUpdate) {
        User user = userRepo.findById(userId).orElseThrow(() -> new RuntimeException("Khong tim thay id" + userId));
        userDTOUpdate.updateEntity(user); // hàm này đã cho user.setter rồi

        // đáng lẽ cần save(user) nhưng ..
    }

    // Nếu không có @Transactional: Bạn thay đổi tên, địa chỉ trên object user,
    // nhưng Spring không biết khi nào bạn "xong việc" để lưu vào Database. Bạn sẽ
    // phải gọi userRepo.save(user) một cách thủ công.

    // Nếu có @Transactional: Spring mở một giao dịch (transaction). Khi hàm kết
    // thúc, nó sẽ tự động kiểm tra: "À, cái object User này lúc đầu tên là A, giờ
    // thành B rồi". Nó sẽ tự chạy lệnh UPDATE xuống DB cho bạn. Cơ chế này gọi là
    // Dirty Checking.

}
