import os
from dotenv import load_dotenv

load_dotenv()

class Settings:
    api_key = os.getenv("API_KEY", "dev-secret-key-change-me")

settings = Settings()
