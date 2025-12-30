# Privacy and Security Implementation

## Overview

This document describes the comprehensive privacy and security measures implemented in the Adaptive Learning Platform to ensure COPPA and FERPA compliance, data protection, and secure handling of sensitive information about neurodivergent children.

## Features Implemented

### 1. Data Encryption

**EncryptionService** (`shared-models/src/main/java/com/adaptivelearning/models/security/EncryptionService.java`)

- Uses AES-256-GCM encryption for data at rest
- Encrypts sensitive personal information including:
  - Parent and teacher email addresses
  - Child notes and personal information
  - Behavioral data
- Automatic IV (Initialization Vector) generation for each encryption operation
- Secure key management through environment variables

**Configuration:**
```yaml
app:
  encryption:
    key: ${ENCRYPTION_KEY}  # Set via environment variable
```

**Generating an Encryption Key:**
```java
EncryptionService encryptionService = new EncryptionService();
String key = encryptionService.generateKey();
// Store this key securely in your key management service
```

### 2. Parental Consent Management

**ParentalConsent Entity** (`shared-models/src/main/java/com/adaptivelearning/models/entity/ParentalConsent.java`)

Tracks all parental consents with:
- Consent type (Platform Usage, Behavioral Data, Educational Sharing, etc.)
- Consent given/denied status
- IP address and user agent for audit trail
- Expiry dates for automatic renewal reminders
- Revocation tracking

**Consent Types:**
- `PLATFORM_USAGE` - General platform usage
- `BEHAVIORAL_DATA` - Collection and processing of behavioral data
- `EDUCATIONAL_SHARING` - Sharing data with teachers/schools
- `AI_ANALYSIS` - AI-powered learning pattern analysis
- `EXTENDED_RETENTION` - Data retention beyond minimum period
- `MARKETING` - Marketing communications
- `RESEARCH_PARTICIPATION` - Anonymized research participation

**API Endpoints:**
```
POST /api/privacy/consent - Record new consent
GET /api/privacy/consent/child/{childId} - Get all consents for a child
POST /api/privacy/consent/revoke-all/{childId} - Revoke all consents
```

### 3. COPPA Compliance

**Children's Online Privacy Protection Act (COPPA) Requirements:**

- Verifiable parental consent for children under 13
- Clear disclosure of data collection practices
- Parental access to child's information
- Ability to revoke consent and delete data
- No conditioning service on unnecessary data collection

**Implementation:**
- `PrivacyComplianceService.isCOPPACompliant()` validates consent requirements
- Automatic consent expiry and renewal reminders
- Age-based consent validation (children under 13 require additional consents)

**API Endpoint:**
```
GET /api/privacy/compliance/coppa/{childId} - Check COPPA compliance status
```

### 4. FERPA Compliance

**Family Educational Rights and Privacy Act (FERPA) Requirements:**

- Parental consent for educational data sharing
- 7-year retention period for educational records
- Secure handling of educational information
- Access controls for teachers and educational institutions

**Implementation:**
- `PrivacyComplianceService.isFERPACompliant()` validates educational sharing consent
- Separate consent type for educational data sharing
- 7-year retention policy for educational records

**API Endpoint:**
```
GET /api/privacy/compliance/ferpa/{childId} - Check FERPA compliance status
```

### 5. Data Export with Anonymization

**DataExportService** (`user-management-service/src/main/java/com/adaptivelearning/users/service/DataExportService.java`)

Provides two types of data export:

**Anonymized Export** (for teachers/therapists):
- Anonymous ID generation (consistent hashing)
- Age ranges instead of exact ages
- Aggregated behavioral patterns
- Summarized learning session data
- No personally identifiable information

**Parental Export** (for parents):
- Complete data access
- Full learning history
- Detailed behavioral data
- All progress metrics

**API Endpoints:**
```
POST /api/privacy/export/anonymized - Export anonymized data
POST /api/privacy/export/parental - Export complete data (parents only)
```

**Example Request:**
```json
{
  "childId": 123,
  "requestedBy": "parent@example.com",
  "exportType": "ANONYMIZED",
  "includeSensoryData": true,
  "includeLearningData": true,
  "includeBehavioralData": true,
  "includeProgressData": true,
  "purpose": "Sharing with therapist",
  "recipientOrganization": "ABC Therapy Center"
}
```

### 6. Data Retention and Automatic Purging

**DataRetentionPolicy Entity** (`shared-models/src/main/java/com/adaptivelearning/models/entity/DataRetentionPolicy.java`)

Defines retention periods for different data types:
- Child Profile: 7 years (FERPA requirement)
- Behavioral Data: 3 years
- Learning Sessions: 3 years
- Sensory Profile: 7 years
- Parental Consent: 7 years

**DataPurgingService** (`user-management-service/src/main/java/com/adaptivelearning/users/service/DataPurgingService.java`)

- Scheduled automatic data purging (daily at 3 AM)
- Purges expired behavioral events
- Purges expired learning sessions
- Purges inactive child profiles
- Dry-run statistics available

**API Endpoints:**
```
GET /api/privacy/admin/purging-stats - Get purging statistics (admin only)
POST /api/privacy/admin/purge/{dataType} - Manually trigger purging (admin only)
POST /api/privacy/admin/init-retention-policies - Initialize default policies (admin only)
```

### 7. Enhanced Security Configuration

**SecurityConfig** (`user-management-service/src/main/java/com/adaptivelearning/users/security/SecurityConfig.java`)

Enhanced security headers:
- HTTP Strict Transport Security (HSTS)
- Content Type Options
- Frame Options (deny)
- Referrer Policy (strict-origin-when-cross-origin)

Role-based access control:
- `PARENT` - Can manage own children, record consent, export data
- `TEACHER` - Can view assigned children, export anonymized data
- `ADMIN` - Full access including data purging and policy management

### 8. Privacy Audit Trail

**privacy_audit_log Table**

Tracks all privacy-related actions:
- Data exports
- Consent changes
- Data access
- Compliance checks
- Data purging operations

Includes:
- Child ID
- Action type and description
- Performed by (user email)
- IP address and user agent
- Timestamp

## Database Schema

New tables added in migration `V2__Add_privacy_tables.sql`:

1. **parental_consents** - Consent records
2. **data_retention_policies** - Retention policy definitions
3. **privacy_audit_log** - Audit trail for privacy actions

Modified tables:
- **child_profiles** - Added compliance tracking columns and increased email field lengths for encryption

## Configuration

### Environment Variables

```bash
# Encryption key (required for production)
ENCRYPTION_KEY=<base64-encoded-256-bit-key>

# Database connection
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/adaptive_learning
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=<secure-password>
```

### Application Properties

```yaml
app:
  encryption:
    key: ${ENCRYPTION_KEY}
  privacy:
    coppa:
      enabled: true
      age-threshold: 13
    ferpa:
      enabled: true
    data-retention:
      auto-purge: true
      purge-schedule: "0 0 3 * * ?"
```

## Usage Examples

### Recording Parental Consent

```bash
curl -X POST http://localhost:8081/api/privacy/consent \
  -H "Content-Type: application/json" \
  -u "parent@example.com:password" \
  -d '{
    "childId": 1,
    "parentEmail": "parent@example.com",
    "consentType": "PLATFORM_USAGE",
    "consentGiven": true,
    "consentText": "I consent to my child using the platform"
  }'
```

### Exporting Anonymized Data

```bash
curl -X POST http://localhost:8081/api/privacy/export/anonymized \
  -H "Content-Type: application/json" \
  -u "teacher@example.com:password" \
  -d '{
    "childId": 1,
    "requestedBy": "teacher@example.com",
    "exportType": "ANONYMIZED",
    "includeSensoryData": true,
    "includeLearningData": true,
    "includeBehavioralData": true,
    "includeProgressData": true,
    "purpose": "Educational planning"
  }'
```

### Checking Compliance Status

```bash
# Check COPPA compliance
curl -X GET http://localhost:8081/api/privacy/compliance/coppa/1 \
  -u "parent@example.com:password"

# Check FERPA compliance
curl -X GET http://localhost:8081/api/privacy/compliance/ferpa/1 \
  -u "parent@example.com:password"
```

## Security Best Practices

1. **Encryption Keys:**
   - Never commit encryption keys to version control
   - Use a secure key management service (AWS KMS, Azure Key Vault, etc.)
   - Rotate keys periodically
   - Use different keys for different environments

2. **Access Control:**
   - Implement proper authentication (OAuth2, JWT)
   - Validate user permissions before data access
   - Log all access to sensitive data

3. **Data Minimization:**
   - Only collect necessary data
   - Purge data according to retention policies
   - Anonymize data when possible

4. **Audit Trail:**
   - Log all privacy-related actions
   - Monitor for suspicious activity
   - Regular compliance audits

5. **Consent Management:**
   - Obtain explicit consent before data collection
   - Provide easy consent revocation
   - Send renewal reminders before expiry
   - Document consent with IP and timestamp

## Compliance Checklist

### COPPA Compliance
- [x] Verifiable parental consent mechanism
- [x] Clear privacy policy disclosure
- [x] Parental access to child's data
- [x] Consent revocation capability
- [x] Data deletion upon request
- [x] Age-based consent validation
- [x] Audit trail for consent

### FERPA Compliance
- [x] Educational data sharing consent
- [x] 7-year retention for educational records
- [x] Secure data handling
- [x] Access controls for educators
- [x] Data export for parents
- [x] Compliance validation

### General Privacy
- [x] Data encryption at rest
- [x] Secure data transmission (HTTPS)
- [x] Role-based access control
- [x] Data anonymization for sharing
- [x] Automatic data purging
- [x] Privacy audit trail
- [x] Data retention policies

## Monitoring and Maintenance

### Scheduled Tasks

1. **Consent Expiry Check** (Daily at 2 AM)
   - Checks for expiring consents
   - Sends renewal reminders
   - Revokes expired consents

2. **Data Purging** (Daily at 3 AM)
   - Purges expired behavioral data
   - Purges expired learning sessions
   - Purges inactive profiles

### Monitoring Metrics

- Number of active consents
- Consent expiry rate
- Data purging statistics
- Compliance check failures
- Data export requests
- Privacy audit log entries

## Support and Questions

For questions about privacy and security implementation, contact the development team or refer to:
- COPPA: https://www.ftc.gov/enforcement/rules/rulemaking-regulatory-reform-proceedings/childrens-online-privacy-protection-rule
- FERPA: https://www2.ed.gov/policy/gen/guid/fpco/ferpa/index.html