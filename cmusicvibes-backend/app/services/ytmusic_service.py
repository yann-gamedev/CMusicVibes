from ytmusicapi import YTMusic
from typing import List, Dict, Any, Optional

ytmusic = YTMusic()

def search_songs(query: str) -> List[Dict[str, Any]]:
    results = ytmusic.search(query, filter="songs")
    mapped_results = []
    for item in results:
        try:
            mapped_results.append({
                "videoId": item.get("videoId"),
                "title": item.get("title"),
                "artist": ", ".join([a.get("name") for a in item.get("artists", [])]),
                "thumbnail": item.get("thumbnails", [{}])[-1].get("url") if item.get("thumbnails") else None,
                "duration": item.get("duration")
            })
        except Exception:
            continue
    return mapped_results

def get_song_metadata(video_id: str) -> Optional[Dict[str, Any]]:
    try:
        song = ytmusic.get_song(video_id)
        video_details = song.get("videoDetails", {})
        return {
            "videoId": video_details.get("videoId"),
            "title": video_details.get("title"),
            "artist": video_details.get("author"),
            "album": None, # get_song might not reliably return album in videoDetails, but we can try to fetch it if needed
            "thumbnail": video_details.get("thumbnail", {}).get("thumbnails", [{}])[-1].get("url") if video_details.get("thumbnail") else None,
            "duration": video_details.get("lengthSeconds")
        }
    except Exception as e:
        print(f"Error fetching metadata for {video_id}: {e}")
        return None

def get_song_lyrics(video_id: str) -> Optional[str]:
    try:
        watch_playlist = ytmusic.get_watch_playlist(videoId=video_id)
        lyrics_id = watch_playlist.get("lyrics")
        if lyrics_id:
            lyrics_dict = ytmusic.get_lyrics(lyrics_id)
            return lyrics_dict.get("lyrics")
    except Exception as e:
        print(f"Error fetching lyrics for {video_id}: {e}")
    return None

def get_home_trending() -> List[Dict[str, Any]]:
    try:
        # For simplicity, we can fetch home or charts
        charts = ytmusic.get_charts(country='US')
        trending_songs = charts.get('trending', {}).get('items', [])
        
        items = []
        for item in trending_songs:
            items.append({
                "videoId": item.get("videoId"),
                "title": item.get("title"),
                "artist": ", ".join([a.get("name") for a in item.get("artists", [])]),
                "thumbnail": item.get("thumbnails", [{}])[-1].get("url") if item.get("thumbnails") else None,
            })
        
        return [
            {
                "title": "Trending Songs",
                "items": items
            }
        ]
    except Exception as e:
        print(f"Error fetching home: {e}")
        return []
