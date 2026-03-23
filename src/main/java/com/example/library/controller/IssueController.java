package com.example.library.controller;

import com.example.library.service.IssueService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/issues")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping
    public String listIssues(Model model, Authentication authentication) {
        if (authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            model.addAttribute("issues", issueService.findAll());
        } else {
            model.addAttribute("issues", issueService.findByUser(authentication.getName()));
        }
        return "issues";
    }

    @PostMapping("/return/{id}")
    public String returnBook(@PathVariable("id") Long id) {
        issueService.returnBook(id);
        return "redirect:/issues";
    }
}
