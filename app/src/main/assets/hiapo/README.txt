Hi Apo DSP integration status:
- This Android client shell loads Discord Web in Android WebView.
- The prior extension bundle depends on extension/browser APIs and cannot simply be pasted into WebView.
- No microphone sender replacement is claimed in this alpha.
- To enable DSP correctly, integrate an Android-native WebRTC audio processing path or a verified WebView WebRTC sender-track bridge, then validate remote audio and stereo.
