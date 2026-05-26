import yt_dlp
from typing import Optional

def get_audio_stream_url(video_id: str) -> Optional[str]:
    ydl_opts = {
        'format': 'bestaudio/best',
        'quiet': True,
        'no_warnings': True,
        'extract_flat': False,
    }
    
    try:
        with yt_dlp.YoutubeDL(ydl_opts) as ydl:
            info = ydl.extract_info(f"https://www.youtube.com/watch?v={video_id}", download=False)
            if 'url' in info:
                return info['url']
            
            # If multiple formats exist, get the best audio one
            formats = info.get('formats', [])
            for f in formats:
                if f.get('acodec') != 'none' and f.get('vcodec') == 'none':
                    return f.get('url')
            
            return None
    except Exception as e:
        print(f"Error extracting stream for {video_id}: {e}")
        return None
