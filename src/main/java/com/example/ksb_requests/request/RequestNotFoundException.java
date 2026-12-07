package com.example.ksb_requests.request;

public class RequestNotFoundException extends RuntimeException {

    public RequestNotFoundException(Integer id) {
        super("Заявка с id " + id + " не найдена");
    }
}