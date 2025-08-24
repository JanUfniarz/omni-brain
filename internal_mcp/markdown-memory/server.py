import os
import sys

from mcp.server import FastMCP

server = FastMCP("markdown-memory")

if len(sys.argv) < 2:
    print("❌ Usage: python server.py <storage_directory>")
    sys.exit(1)

STORAGE_DIR = os.path.abspath(sys.argv[1])

def get_file(name: str):
    return os.path.join(STORAGE_DIR, name + ".md")


@server.tool()
async def list_thoughts() -> str:
    """
    Lists all saved thoughts in memory.
    """

    files = [f[:-3] for f in os.listdir(STORAGE_DIR) if f.endswith(".md")]

    if not files:
        return "⚠️ No thoughts saved yet."

    return "📝 Saved thoughts:\n" + "\n".join(f"- {name}" for name in files)


@server.tool()
async def save_thought(name: str, content: str) -> str:
    """
    Saves a thought to a file in memory.

    Args:
        name (str): The name of the thought.
        content (str): The content of the thought to save.

    Returns:
        str: Confirmation message.
    """


    with open(get_file(name), "w") as f:
        f.write(content)

    return f"✅ {name} thought saved."


@server.tool()
async def read_thought(name: str) -> str:
    """
    Reads a thought from a file in memory.

    Args:
        name (str): The name of the thought to read.

    Returns:
        str: The content of the thought or an error message if it does not exist.
    """


    path = get_file(name)
    if not os.path.exists(path):
        return f"⚠️ Thought '{name}' does not exist."

    with open(path, "r") as f:
        return f.read()


if __name__ == "__main__":
    server.run()
