# TODO Application Persistence Issue - Detailed Fix Plan

## Problem Analysis
**Current Situation:**
- ✅ Persistence code is implemented (save/load functionality exists)
- ✅ JSON file (`tasks.json`) is created and contains data
- ✅ Data is saved correctly with proper null values
- ❌ Application fails to load saved data on startup
- ❌ Shows "Cannot parse null string" errors
- ❌ Falls back to sample data instead of using saved tasks

## Root Cause Identified
The issue is in the **JSON parsing logic** in the `extractValue` method. The current regex pattern fails to properly parse:
1. Boolean values (`true`/`false`) from JSON
2. Numeric values (task IDs)
3. Proper field boundaries in JSON structure

## Solution Plan

### 1. Fix JSON Parsing Method (extractValue)
**Problem:** Current regex `"fieldName"\\s*:\\s*([^",\\}]+)` is too greedy
**Solution:** Create precise regex patterns for each data type:
- **Boolean values**: `"completed": true` or `"completed": false`
- **Numeric values**: `"id": 1`
- **String values**: `"title": "Some text"`
- **Null values**: `"completedDate": null`

### 2. Enhance Error Handling
**Problem:** Application crashes silently and falls back to sample data
**Solution:** Add robust error handling with detailed logging

### 3. Validate JSON Structure
**Problem:** No validation before parsing
**Solution:** Add JSON format validation

### 4. Test Complete Save/Load Cycle
**Problem:** No systematic testing
**Solution:** Verify the entire persistence workflow

## Implementation Steps

### Step 1: Fix extractValue Method
Replace the current parsing logic with better regex patterns that handle:
- Boolean parsing for `"completed": true/false`
- Integer parsing for `"id": 1`
- String parsing for text fields
- Null value detection

### Step 2: Improve parseTaskBlock Error Handling
Add detailed error logging and graceful fallback mechanisms

### Step 3: Test and Verify
1. Compile the fixed code
2. Run application and verify it loads existing data
3. Add/modify tasks and verify persistence
4. Test complete application lifecycle

### Step 4: Update Documentation
Update the TODO_PLAN.md with fix details

## Expected Outcome
- ✅ Application starts without errors
- ✅ Saved tasks are loaded from `tasks.json`
- ✅ All task operations persist between sessions
- ✅ No fallback to sample data
- ✅ Clean, error-free operation

## Files to Modify
1. **todo.java**: Fix JSON parsing logic in `extractValue` method
2. **TODO_PLAN.md**: Update with fix documentation
3. **tasks.json**: Will work correctly after fix

## Testing Scenarios
1. **Load Test**: Start app → should load existing tasks from JSON
2. **Add Test**: Add task → close app → restart → task should persist
3. **Edit Test**: Edit task → close app → restart → changes should persist
4. **Complete Test**: Mark complete → close app → restart → status should persist
5. **Delete Test**: Delete task → close app → restart → task should remain deleted

## Technical Details
The fix involves updating the `extractValue` method in `todo.java` to use more precise regex patterns that can correctly parse JSON boolean and numeric values without matching across field boundaries.

