# AI-Powered Investment Analysis Features

This document provides an overview of the AI-powered features available in the FINCAP Investment Hub API, including how to use and extend them.

## Table of Contents
- [Overview](#overview)
- [Setup](#setup)
- [Available Endpoints](#available-endpoints)
- [Configuration](#configuration)
- [Extending the AI Features](#extending-the-ai-features)
- [Testing](#testing)
- [Best Practices](#best-practices)

## Overview
The AI-powered features leverage OpenAI's GPT models to provide intelligent investment analysis, comparison, and strategy generation. These features are implemented as REST endpoints that can be easily integrated with the frontend or other services.

## Setup

1. **API Key Configuration**
   - Obtain an API key from [OpenAI](https://platform.openai.com/)
   - Set the API key in your environment variables or `application.properties`:
     ```properties
     OPENAI_API_KEY=your-api-key-here
     ```

2. **Dependencies**
   The required dependencies are already included in `pom.xml`:
   ```xml
   <dependency>
       <groupId>com.theokanning.openai-gpt3-java</groupId>
       <artifactId>service</artifactId>
       <version>0.16.0</version>
   </dependency>
   ```

## Available Endpoints

### 1. Analyze Investment Instrument

**Endpoint**: `POST /api/v1/ai/analysis/analyze-instrument`

Analyzes a single investment instrument and provides detailed insights.

**Request Parameters**:
- `instrumentName` (required): Name of the investment instrument
- `instrumentDetails` (required): Additional details about the instrument
- `marketContext` (optional): Current market context or trends

**Example Request**:
```http
POST /api/v1/ai/analysis/analyze-instrument
Content-Type: application/x-www-form-urlencoded

instrumentName=TechCorp%20Stock&instrumentDetails=Technology%20company%20focused%20on%20AI&marketContext=Tech%20sector%20is%20growing
```

**Example Response**:
```json
{
  "success": true,
  "data": "Detailed analysis of TechCorp Stock...",
  "timestamp": "2024-07-18T15:36:21.123456"
}
```

### 2. Compare Investment Instruments

**Endpoint**: `POST /api/v1/ai/analysis/compare-instruments`

Compares multiple investment instruments based on specified criteria.

**Request Parameters**:
- `instrumentNames` (required): List of instrument names to compare
- `criteria` (required): Comparison criteria (e.g., "risk and return")
- `investorProfile` (optional): Investor's risk profile and preferences

**Example Request**:
```http
POST /api/v1/ai/analysis/compare-instruments
Content-Type: application/x-www-form-urlencoded

instrumentNames=Stock%20A&instrumentNames=Stock%20B&criteria=risk%20and%20return&investorProfile=Moderate%20risk%20tolerance
```

### 3. Generate Investment Strategy

**Endpoint**: `POST /api/v1/ai/analysis/generate-strategy`

Generates a personalized investment strategy based on user profile.

**Request Parameters**:
- `userProfile` (required): User's financial situation and goals
- `riskTolerance` (required): Risk tolerance level (conservative, moderate, aggressive)
- `investmentHorizon` (required): Investment time horizon (e.g., "5 years")

## Configuration

AI features can be configured in `application.properties`:

```properties
# OpenAI Configuration
openai.api-key=${OPENAI_API_KEY}
openai.model=gpt-4
openai.temperature=0.7
openai.max-tokens=1000
openai.enabled=true
openai.max-instruments-to-compare=5
openai.max-response-length=10000
```

## Extending the AI Features

1. **Adding New AI-Powered Endpoints**
   - Create a new method in `InvestmentAnalysisService`
   - Add a corresponding endpoint in `AiAnalysisController`
   - Document the endpoint with OpenAPI annotations

2. **Customizing Prompts**
   - Modify the prompt templates in `InvestmentAnalysisService`
   - Consider adding more context or specific instructions for better results

3. **Adding New AI Models**
   - The service is designed to be extensible for different AI providers
   - Implement a new service class following the same pattern

## Testing

### Unit Tests
```bash
mvn test -Dtest=InvestmentAnalysisServiceTest
```

### Integration Tests
```bash
mvn test -Dtest=AiAnalysisControllerIntegrationTest
```

## Best Practices

1. **Rate Limiting**
   - Implement rate limiting to prevent excessive API calls to OpenAI
   - Cache responses when appropriate to reduce costs and improve performance

2. **Error Handling**
   - Always handle API failures gracefully
   - Provide meaningful error messages to users

3. **Security**
   - Never expose API keys in client-side code
   - Use environment variables for sensitive information
   - Implement proper authentication and authorization

4. **Cost Management**
   - Monitor API usage and costs
   - Set appropriate limits on response length and complexity
   - Consider implementing usage quotas for users
