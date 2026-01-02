# TODO Application Persistence Fix Plan

## Problem Analysis
The todo application has persistence functionality implemented but is failing to load saved data due to JSON parsing errors. The specific issues are:

1. **JSON Generation Issue**: The application generates JSON with proper `null` values but has parsing problems
2. **Parsing Logic Error**: The `extractValue` method fails to properly parse boolean and numeric values from JSON
3. **Error Handling**: Application shows "Cannot parse null string" errors and falls back to sample data

## Root Cause
The JSON parsing in the `extractValue` method cannot properly handle:
- Boolean values (`true`/`false`)
- Numeric values (integers)
- Proper matching of values followed by commas or closing braces

## Solution Plan

### 1. Fix JSON Parsing Logic
- **Problem**: Current regex pattern `"fieldName"\\s*:\\s*([^",\\}]+)` is too greedy and matches across fields
- **Solution**: Use more precise regex patterns with lookahead/lookbehind to match exact field values
- **Implementation**: Update `extractValue` method with better regex patterns

### 2. Enhance Error Handling
- **Problem**: Application crashes on parsing errors and falls back to sample data
- **Solution**: Add robust error handling with detailed logging
- **Implementation**: Improve exception handling in `parseTaskBlock` method

### 3. Validate JSON Format
- **Problem**: No validation of JSON structure before parsing
- **Solution**: Add JSON structure validation
- **Implementation**: Validate file format before attempting to parse

### 4. Testing and Verification
- **Problem**: No systematic testing of persistence functionality
- **Solution**: Create test scenarios to verify the fix works
- **Implementation**: Test complete save/load cycle

## Implementation Steps

### Step 1: Fix ExtractValue Method
Update regex patterns to properly handle:
- Boolean values: `"completed": true` or `"completed": false`
- Numeric values: `"id": 1`
- String values: `"title": "Some text"`
- Null values: `"completedDate": null`

### Step 2: Improve Error Handling
Add detailed error logging and graceful fallback mechanisms

### Step 3: Test the Fix
1. Run application and verify it loads existing data
2. Add/modify tasks and close application
3. Restart application and verify changes persist

### Step 4: Update Documentation
Update TODO_PLAN.md with the fix details

## Expected Outcome
- Application successfully loads saved tasks from `tasks.json`
- All task modifications persist between application sessions
- No parsing errors or fallback to sample data
- Clean, error-free startup and operation

## Testing Scenarios
1. **Initial Load**: Application starts and loads existing tasks from JSON
2. **Add Task**: Add new task, close app, restart - task should persist
3. **Edit Task**: Modify existing task, close app, restart - changes should persist
4. **Complete Task**: Mark task as complete, close app, restart - status should persist
5. **Delete Task**: Delete task, close app, restart - task should remain deleted

## Files to Modify
- `todo.java`: Fix JSON parsing logic and error handling
- `TODO_PLAN.md`: Update with fix details
- `tasks.json`: Will be regenerated with proper format after fix

