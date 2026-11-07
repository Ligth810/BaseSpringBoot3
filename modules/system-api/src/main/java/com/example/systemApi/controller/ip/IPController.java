package com.example.systemApi.controller.ip;

import com.example.common.core.utils.ServletUtils;
import com.example.common.core.utils.ip.AddressUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ip")
@Tag(name = "IP相关")
public class IPController {

    @GetMapping("/getIP")
    @Operation(summary = "获取当前IP")
    public String getIP() {
        String ip = ServletUtils.getClientIP();
        String address = AddressUtils.getRealAddressByIP(ip);
        return "当前IP：" + ip + "，当前地址：" + address;
    }
}
