---
name: vdk-voice
description: Voice: questions that name the app, starting the app by a phrase, replies, and transcripts
---

# Voice

- `visor.voice.requests(listOf("the garage"))` brings the wearer's questions that hold one of the app's phrases while
  collected; answer each with `visor.voice.reply(request, text)` within about 20 seconds.
- To start the app by voice, declare an activity with action `com.macedonga.visor.kit.action.VOICE` and the
  meta-data `com.macedonga.visor.kit.VOICE_PHRASES` (a string array); read the question with
  `VoiceLaunch.request(intent)`.
- `visor.voice.transcripts(TranscriptRequest { partials = true })` turns what the glasses hear into text; partial
  transcripts replace each other until the finished one.
- `visor.assistant.listening` tells when the glasses' microphone opens and closes for the assistant, never what it
  hears, to prepare while the wearer still speaks. It needs the scope `Scope.LISTENING` and Visor 4.3.0.
- `visor.assistant.ask(text)` asks the assistant a question of the app's own and returns the turn with its answer,
  within about a minute; the glasses say nothing. Pass the turn's `conversation` to go on with it. It needs the scope
  `Scope.QUESTIONS` and Visor 4.10.0. Each question may cost the person money, so ask only when they do.

Details: `read_vdk_doc` with `voice-and-assistant`.
