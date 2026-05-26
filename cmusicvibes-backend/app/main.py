from flask import Flask, request, jsonify
from flask_cors import CORS
from app.services.ytmusic_service import search_songs, get_song_metadata, get_song_lyrics, get_home_trending
from app.services.stream_service import get_audio_stream_url
from app.config import settings
from functools import wraps

app = Flask(__name__)
CORS(app)

def require_api_key(f):
    @wraps(f)
    def decorated_function(*args, **kwargs):
        if request.headers.get('X-API-Key') == settings.api_key:
            return f(*args, **kwargs)
        else:
            return jsonify({"error": "Unauthorized"}), 403
    return decorated_function

@app.route('/health')
def health_check():
    return jsonify({"status": "ok"})

@app.route('/api/secure-health')
@require_api_key
def secure_health_check():
    return jsonify({"status": "ok", "message": "API Key is valid"})

@app.route('/api/search')
@require_api_key
def search():
    q = request.args.get('q')
    if not q:
        return jsonify({"error": "Query parameter 'q' is required"}), 400
    results = search_songs(q)
    return jsonify({"results": results})

@app.route('/api/stream/<video_id>')
@require_api_key
def stream(video_id):
    url = get_audio_stream_url(video_id)
    if not url:
        return jsonify({"error": "Audio stream not found"}), 404
    return jsonify({"url": url, "format": "audio/mp4"})

@app.route('/api/lyrics/<video_id>')
@require_api_key
def lyrics(video_id):
    lyrics_text = get_song_lyrics(video_id)
    if not lyrics_text:
        return jsonify({"error": "Lyrics not found"}), 404
    return jsonify({"lyrics": lyrics_text, "source": "ytmusic"})

@app.route('/api/song/<video_id>')
@require_api_key
def song(video_id):
    metadata = get_song_metadata(video_id)
    if not metadata:
        return jsonify({"error": "Song metadata not found"}), 404
    return jsonify(metadata)

@app.route('/api/home')
@require_api_key
def home():
    sections = get_home_trending()
    return jsonify({"sections": sections})

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=8000, debug=True)
