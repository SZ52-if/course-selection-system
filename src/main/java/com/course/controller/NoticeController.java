package com.course.controller;

import com.course.dto.ApiResponse;
import com.course.model.Notice;
import com.course.model.User;
import com.course.repository.NoticeRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    private final NoticeRepository noticeRepository;

    public NoticeController(NoticeRepository noticeRepository) {
        this.noticeRepository = noticeRepository;
    }

    @GetMapping
    public ApiResponse<List<Notice>> list() {
        return ApiResponse.success(noticeRepository.findAllByOrderByCreatedAtDesc());
    }

    @PostMapping
    public ApiResponse<Notice> create(@RequestBody Notice notice, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) return ApiResponse.error(401, "未登录");
        notice.setPublisherId(user.getId());
        return ApiResponse.success("发布成功", noticeRepository.save(notice));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        if (!noticeRepository.existsById(id)) {
            return ApiResponse.error(404, "公告不存在");
        }
        noticeRepository.deleteById(id);
        return ApiResponse.success("删除成功", null);
    }
}
