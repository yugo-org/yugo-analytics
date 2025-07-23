Absolutely, here’s the **device provisioning flow** in your Yugo project with the `yugo-admin` service managing device registration securely:

---

### 1. **Admin logs in via `yugo-auth`**

* Admin authenticates and gets a JWT token that includes their `user_id` and `role=ADMIN`.
* This JWT token will be used to authenticate all subsequent requests to the `yugo-admin` service.

---

### 2. **Admin requests a device provisioning token**

* Admin calls `POST /api/admin/device/provision-token` on the `yugo-admin` service.
* The request includes a description and expiration time for the token.
* `yugo-admin` creates a **unique provisioning token** (UUID), stores it in the `device_provision_tokens` table along with metadata:

  * `created_by` (admin's user\_id)
  * `expires_at` (based on admin input)
  * `used = false`
* The token is returned to the admin.

---

### 3. **Admin sends the provisioning token to the device installer or integrator**

* The installer (or authorized personnel) uses this token to register a physical device (NFC reader, QR scanner, etc.).
* This token acts like a "one-time pass" that proves the device registration is authorized.

---

### 4. **Device registers with the backend (`yugo-token` service)**

* The device sends a registration request to the `yugo-token` service, including:

  * The provisioning token received from admin.
  * Device info: device\_id, public\_key, location, device\_name, curve\_type, etc.
* The `yugo-token` service validates:

  * The provisioning token exists and is **valid** (not expired, not used).
  * The token matches the device info expected.
* Upon success:

  * `yugo-token` saves the new device record in the `tap_devices` table.
  * Marks the provisioning token as `used` and sets `used_at`.
  * Links the provisioning token to the newly created device record.

---

### 5. **Device is now active and can issue tokens**

* The device is authorized and active (`is_active = true`).
* It can start generating signed tap tokens (ECDSA signatures) for fare collection.
* User apps and backend services trust this device because it was registered securely via an authorized token.

---

### 6. **Ongoing administration and audit**

* Admins can list all provisioning tokens created, see usage status.
* Audit logs track every registration, token use, and revocation events.
* Expired or compromised tokens/devices can be revoked or disabled by admins through the `yugo-admin` service.

---

### Summary flow diagram

```text
Admin -> (login) -> yugo-auth -> JWT token
Admin -> (request token) -> yugo-admin -> create provision_token -> return token UUID
Installer -> (register device with token) -> yugo-token -> validate token -> create tap_device -> mark token used
Device -> (active) -> issue tokens for users tap-in/out
Admin -> (monitor/manage tokens & devices) -> yugo-admin
```

---

**This approach ensures:**

* Only authorized admins can generate provisioning tokens.
* Devices can only register if they present a valid token.
* Traceability of who provisioned what device and when.
* Separation of concerns:

  * `yugo-auth` handles authentication & user roles.
  * `yugo-admin` handles admin workflows & provisioning.
  * `yugo-token` handles device registration and token issuance.

---

If you want, I can also help you with the **actual device registration endpoint in `yugo-token` service** that consumes the provisioning token and creates the device record. Would you like that?
