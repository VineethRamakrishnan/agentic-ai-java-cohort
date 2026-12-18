package com.telusko.controller;

import com.telusko.service.TeluskoService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class TeluskoController
{
    private TeluskoService service;

    public TeluskoController(TeluskoService service)
    {
        this.service=service;
    }
    @GetMapping("/info")
    public String getInfo(@RequestParam("question") String question)
    {
       return  service.getInfo(question);
    }
    @GetMapping("/date-time")
    public String getCurrentDateTimeOfCity(@RequestParam("question") String question)
    {
        return  service.getCurrentDateTime(question);
    }
    @GetMapping("/news")
    public String getLatestNews(@RequestParam("question") String question)
    {
        return  service.getNews(question);
    }
    @GetMapping("/calc")
    public String getCalc(@RequestParam("question") String question)
    {
        return  service.calc(question);
    }

    @GetMapping("/order-related")
    public String getOrderInfo(@RequestParam("question") String question)
    {
        return  service.orderService(question);
    }
}
