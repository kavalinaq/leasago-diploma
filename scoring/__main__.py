"""Read one affordability request from stdin and write one result to stdout."""

import json
import sys
from dataclasses import asdict
from decimal import Decimal, DecimalException

from .affordability import calculate_affordability


def main() -> int:
    try:
        request = json.load(sys.stdin, parse_float=Decimal, parse_int=Decimal)
        if not isinstance(request, dict):
            raise ValueError("Expected a JSON object")
        result = calculate_affordability(**request)
    except (DecimalException, TypeError, ValueError) as error:
        print(f"Invalid affordability request: {error}", file=sys.stderr)
        return 2

    response = asdict(result)
    response["requires_review"] = result.requires_review
    print(json.dumps(response, default=str))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
