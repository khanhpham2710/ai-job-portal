package com.khanh.job.job_portal_api_gateway.controller;

import com.khanh.job.common.BaseController;
import com.khanh.job.common.BaseQueryModel;
import com.khanh.job.common.QueryModel;
import com.khanh.job.domain.SortOrder;
import com.khanh.job.dto.response.ApiResponse;
import com.khanh.job.dto.response.PaginationResponse;
import com.khanh.job.exception.NotFoundException;
import com.khanh.job.exception.ValidationException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/home")
public class HomeController extends BaseController {

    @GetMapping
    public ApiResponse<String> Home() {
        return createSuccessResponse("Hello World");
    }

    @GetMapping("/list")
    public ApiResponse<List<String>> HomeList() {
        return createSuccessResponse(new ArrayList<>() {
            {
                add("Hello World 1");
                add("Hello World 2");
            }
        });
    }

    @GetMapping("/pagination")
    public PaginationResponse<String> HomePagination(@QueryModel BaseQueryModel queryModel) {
        List<String> list = new ArrayList<>() {
            {
                add("Hello World 1");
                add("Hello World 2");
                add("Hello World 3");
            }
        };

        List<String> sorted = list.stream().sorted(String::compareTo).toList();
        if (queryModel.getOrderBy() == SortOrder.ASC) {
            list = sorted;
        } else {
            list = sorted.reversed();
        }

        return PaginationResponse.pagination(list, queryModel.getPage(), queryModel.getPageSize(), list.size());
    }

    @GetMapping("/delay/{delay}")
    public ApiResponse<Map<String, String>> delay(@PathVariable long delay) {
        Thread currentThread = Thread.currentThread();

        try {
            Thread.sleep(delay * 1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        Map<String, String> response = new HashMap<>();

        response.put("Thread name", currentThread.getName());
        response.put("Thread class", currentThread.getClass().getName());
        response.put("Virtual", Boolean.toString(currentThread.isVirtual()));

        return createSuccessResponse(response);
    }

    @GetMapping("/error/{error}")
    public ApiResponse<String> error(@PathVariable String error) throws Exception {
        if ("validation".equals(error)) {
            throw new ValidationException("validation");
        }

        if ("notfound".equals(error)) {
            throw new NotFoundException("not found");
        }

        if ("internal".equals(error)) {
            throw new Exception("internal");
        }

        return createSuccessResponse("No error");
    }

    public record Payload(String field) {}

    @PutMapping
    public ApiResponse<String> UpdateHome(@RequestBody Payload payload) {
        return createSuccessResponse(payload.field);
    }
}
