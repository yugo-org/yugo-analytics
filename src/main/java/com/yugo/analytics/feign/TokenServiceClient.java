package com.yugo.analytics.feign;

import com.yugo.analytics.dto.token.ProvisionTokenCreateRequest;
import com.yugo.analytics.dto.token.ProvisionTokenResponse;
import com.yugo.common.dto.token.AuditLogDTO;
import com.yugo.common.dto.token.TokenDTO;
import com.yugo.common.dto.token.device.DeviceRegisterRequest;
import com.yugo.common.dto.token.device.DeviceRegisterResponse;
import com.yugo.common.dto.token.device.TapDeviceDTO;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@FeignClient(name = "yugo-token", url = "${services.token}")
public interface TokenServiceClient {

    @GetMapping("/api/devices")
    List<TapDeviceDTO> getAllDevices();

    @PostMapping("/api/devices/register")
    DeviceRegisterResponse registerDevice(@RequestBody DeviceRegisterRequest request);

    @GetMapping("/api/devices/{deviceId}")
    TapDeviceDTO getDeviceById(@PathVariable("deviceId") UUID deviceId);

    @DeleteMapping("/api/devices/{deviceId}")
    ResponseEntity<String> deleteDevice(@PathVariable("deviceId") UUID deviceId);

    @GetMapping("/api/devices/admin/provision-tokens")
    List<ProvisionTokenResponse> getAllProvisionTokens();

    @PostMapping("/api/devices/admin/provision-tokens/new")
    ResponseEntity<ProvisionTokenResponse> createProvisionToken(@Valid @RequestBody ProvisionTokenCreateRequest request);

    @GetMapping("/api/devices/admin/provision-tokens/{token}")
    ResponseEntity<ProvisionTokenResponse> getProvisionToken(@PathVariable UUID token);


    @GetMapping("/api/token")
    ResponseEntity<List<TokenDTO>> getAllTokens();

    @GetMapping("/api/token/audit-logs")
    ResponseEntity<List<AuditLogDTO>> getAllAuditLogs();








}

