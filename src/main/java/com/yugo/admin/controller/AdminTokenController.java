package com.yugo.admin.controller;

import com.yugo.admin.dto.token.ProvisionTokenCreateRequest;
import com.yugo.admin.dto.token.ProvisionTokenResponse;
import com.yugo.admin.feign.TokenServiceClient;
import com.yugo.common.dto.token.AuditLogDTO;
import com.yugo.common.dto.token.TokenDTO;
import com.yugo.common.dto.token.device.DeviceRegisterRequest;
import com.yugo.common.dto.token.device.DeviceRegisterResponse;
import com.yugo.common.dto.token.device.TapDeviceDTO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminTokenController {
    private final TokenServiceClient tokenServiceClient;


    @GetMapping("/devices")
    @Operation(
            summary = "Get all registered devices",
            description = "Retrieves a list of all devices registered in the system."
    )
    List<TapDeviceDTO> getAllDevices(){
        return tokenServiceClient.getAllDevices();
    }

    @PostMapping("/devices/register")
    @Operation(
            summary = "Register a new device",
            description = "Registers a new tap device in the system with the provided details."
    )
    DeviceRegisterResponse registerDevice(@RequestBody DeviceRegisterRequest request){
        return tokenServiceClient.registerDevice(request);

    }

    @GetMapping("/devices/{deviceId}")
    @Operation(
            summary = "Get device by ID",
            description = "Retrieves the details of a specific device registered in the system by its ID."
    )
    TapDeviceDTO getDeviceById(@PathVariable("deviceId") UUID deviceId){
        return tokenServiceClient.getDeviceById(deviceId);
    }

    @DeleteMapping("/devices/{deviceId}")
    @Operation(
            summary = "Delete device by ID",
            description = "Deletes a specific device registered in the system by its ID."
    )
    ResponseEntity<String> deleteDevice(@PathVariable("deviceId") UUID deviceId){
        return tokenServiceClient.deleteDevice(deviceId);
    }

    @GetMapping("/devices/admin/provision-tokens")
    @Operation(
            summary = "Get all provision tokens",
            description = "Retrieves a list of all provision tokens available in the system."
    )
    List<ProvisionTokenResponse> getAllProvisionTokens(){
        return tokenServiceClient.getAllProvisionTokens();
    }

    @PostMapping("/devices/admin/provision-tokens/new")
    @Operation(
            summary = "Create a new provision token",
            description = "Creates a new provision token with the provided details. This token can be used to provision devices."
    )
    ResponseEntity<ProvisionTokenResponse> createProvisionToken(@Valid @RequestBody ProvisionTokenCreateRequest request){
        return tokenServiceClient.createProvisionToken(request);
    }

    @GetMapping("/devices/admin/provision-tokens/{token}")
    @Operation(
            summary = "Get provision token by ID",
            description = "Retrieves the details of a specific provision token by its ID."
    )
    ResponseEntity<ProvisionTokenResponse> getProvisionToken(@PathVariable UUID token){
        return tokenServiceClient.getProvisionToken(token);
    }


    @GetMapping("/token")
    @Operation(
            summary = "Get all tokens",
            description = "Retrieves a list of all tokens available in the system."
    )
    ResponseEntity<List<TokenDTO>> getAllTokens(){
        return tokenServiceClient.getAllTokens();
    }

    @GetMapping("/token/audit-logs")
    @Operation(
            summary = "Get all audit logs",
            description = "Retrieves a list of all audit logs related to token operations."
    )
    ResponseEntity<List<AuditLogDTO>> getAllAuditLogs(){
        return tokenServiceClient.getAllAuditLogs();
    }
}
