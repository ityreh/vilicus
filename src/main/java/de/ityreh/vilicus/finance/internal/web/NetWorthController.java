package de.ityreh.vilicus.finance.internal.web;

import de.ityreh.vilicus.finance.internal.service.NetWorthService;
import de.ityreh.vilicus.finance.internal.web.dto.NetWorthDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/finance/net-worth")
@RequiredArgsConstructor
public class NetWorthController {

    private final NetWorthService netWorthService;

    @GetMapping
    public NetWorthDto netWorth() {
        return netWorthService.netWorth();
    }
}
