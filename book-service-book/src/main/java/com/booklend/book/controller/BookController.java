package com.booklend.book.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booklend.book.service.BookService;
import com.booklend.common.entity.Book;
import com.booklend.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/book")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /**
     * 书籍列表（分页，支持keyword和category参数模糊搜索）
     */
    @GetMapping("/list")
    public R<Page<Book>> list(@RequestParam(defaultValue = "1") Integer page,
                               @RequestParam(defaultValue = "10") Integer size,
                               @RequestParam(required = false) String keyword,
                               @RequestParam(required = false) String category) {
        return R.ok(bookService.list(page, size, keyword, category));
    }

    /**
     * 书籍详情
     */
    @GetMapping("/detail/{id}")
    public R<Book> detail(@PathVariable Long id) {
        Book book = bookService.detail(id);
        if (book == null) {
            return R.fail("书籍不存在");
        }
        return R.ok(book);
    }

    /**
     * 书籍搜索（模糊匹配书名/作者）
     */
    @GetMapping("/search")
    public R<Page<Book>> search(@RequestParam(required = false) String keyword,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(bookService.list(page, size, keyword, null));
    }

    /**
     * 添加书籍（管理员）
     */
    @PostMapping
    public R<Object> add(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                          @RequestBody Book book) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        bookService.add(book);
        return R.ok("添加成功");
    }

    /**
     * 修改书籍（管理员）
     */
    @PutMapping
    public R<Object> update(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                             @RequestBody Book book) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        bookService.update(book);
        return R.ok("修改成功");
    }

    /**
     * 删除书籍（管理员，逻辑删除）
     */
    @DeleteMapping("/{id}")
    public R<Object> delete(@RequestHeader(value = "X-Admin-Id", required = false) Long adminId,
                             @PathVariable Long id) {
        if (adminId == null) {
            return R.unauthorized("请先登录管理员账号");
        }
        bookService.delete(id);
        return R.ok("删除成功");
    }
}
