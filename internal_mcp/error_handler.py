import json
from functools import wraps


def jason_safe(func):
    @wraps(func)
    async def wrapper(raw_args: str):
        try:
            return await func(raw_args)
        except (json.JSONDecodeError, KeyError):
            return "❌ Invalid JSON format. Please provide a valid JSON string."
        except Exception as e:
            return "❌ An unexpected error occurred: " + str(e)
    return wrapper