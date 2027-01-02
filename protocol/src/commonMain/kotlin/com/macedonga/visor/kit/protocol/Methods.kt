package com.macedonga.visor.kit.protocol

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.builtins.serializer

/**
 * Every method Visor answers. A method without params takes [Unit], which is `{}` on the wire, and a method with
 * nothing to return answers [Unit].
 */
public object Methods {
    /** Opens a session: the app says what it speaks, Visor says what it answers and what the app may do. */
    public val HELLO: Method<Hello, Welcome> = Method(
        "kit.hello", null, 1,
        "Starts a session and returns what Visor answers and which scopes the app holds.",
        Hello.serializer(), Welcome.serializer(),
    )

    public val GLASSES_STATUS: Method<Unit, GlassesStatus> = Method(
        "glasses.status", Scope.STATE, 1,
        "Returns the glasses' link, model, battery, and whether they are worn, folded or recording.",
        Unit.serializer(), GlassesStatus.serializer(),
    )

    /** Every pair set up in Visor, the active one marked. */
    public val GLASSES_PAIRS: Method<Unit, List<GlassesPair>> = Method(
        "glasses.pairs", Scope.PAIRS, 1,
        "Lists every pair of glasses set up in Visor, with its name, model, looks and last battery.",
        Unit.serializer(), ListSerializer(GlassesPair.serializer()),
    )

    /**
     * Makes [PairSelection.serial] the active pair: Visor lets go of the pair connected now and connects to it, as when
     * the person picks it on Visor's home. Answers once Visor has switched, before the new pair is connected. Fails
     * with [ErrorCode.INVALID_PARAMS] and reason `not_found` for a serial Visor has not set up, with
     * [ErrorCode.BUSY] while a Live view or an import holds the glasses, and with [ErrorCode.NOT_CONNECTED] while the
     * person has Visor turned off.
     */
    public val GLASSES_SELECT: Method<PairSelection, GlassesPair> = Method(
        "glasses.select", Scope.PAIRS, 1,
        "Makes another pair of glasses the active one, the pair every other method acts on.",
        PairSelection.serializer(), GlassesPair.serializer(),
    )

    /**
     * Fails with [ErrorCode.NOT_CONNECTED], [ErrorCode.BUSY] while a video records, [ErrorCode.TIMEOUT] when the
     * glasses do not take it, and the reasons of [CAPTURES_IMPORT] when the import fails.
     */
    public val CAMERA_PHOTO: Method<PhotoRequest, Capture> = Method(
        "camera.photo", Scope.CAMERA, 1,
        "Takes a photo with the glasses and, unless asked not to, imports it into the phone's gallery.",
        PhotoRequest.serializer(), Capture.serializer(),
    )

    /** Answers once the glasses say they record. */
    public val CAMERA_VIDEO_START: Method<VideoRequest, Unit> = Method(
        "camera.video.start", Scope.CAMERA, 1,
        "Starts a video or a hyperlapse on the glasses.",
        VideoRequest.serializer(), Unit.serializer(),
    )

    /** Answers once the glasses say they stopped, or at once when no video runs. */
    public val CAMERA_VIDEO_STOP: Method<Unit, Unit> = Method(
        "camera.video.stop", Scope.CAMERA, 1,
        "Stops the video the glasses record.",
        Unit.serializer(), Unit.serializer(),
    )

    /**
     * Takes a photo with the camera that [Feeds.CAMERA_LIVE] streams, while it streams, at the glasses' full photo
     * size. Fails with [ErrorCode.BUSY] when the Live is not running, and [ErrorCode.TIMEOUT] when no photo comes.
     */
    public val CAMERA_LIVE_PHOTO: Method<Unit, LivePhoto> = Method(
        "camera.live.photo", Scope.CAMERA, 1,
        "Takes a photo while the camera is live, without stopping the stream.",
        Unit.serializer(), LivePhoto.serializer(),
    )

    public val CAPTURES_LIST: Method<Unit, List<Capture>> = Method(
        "captures.list", Scope.CAMERA, 1,
        "Lists the photos and videos on the glasses that the phone does not have yet.",
        Unit.serializer(), ListSerializer(Capture.serializer()),
    )

    /**
     * Answers with the capture once it is in the gallery, at once when it already is. A failed import has one of
     * these as its [Failure.reason]: `not_found` (no capture with that id), `wifi_off`, `wifi_stuck` (only turning
     * Wi-Fi off and on helps), `wifi_failed`, `glasses_did_not_join`, `no_wifi_session`, `not_allowed`, `cut_off`
     * (the glasses went away halfway), `damaged`, `not_saved` (the gallery refused it) or `failed`.
     */
    public val CAPTURES_IMPORT: Method<ImportRequest, Capture> = Method(
        "captures.import", Scope.CAMERA, 1,
        "Copies a photo or video from the glasses into the phone's gallery over Wi-Fi Direct.",
        ImportRequest.serializer(), Capture.serializer(),
    )

    public val BAND_STATUS: Method<Unit, BandStatus> = Method(
        "band.status", Scope.BAND, 1,
        "Returns the Neural Band's link, battery and wrist.",
        Unit.serializer(), BandStatus.serializer(),
    )

    /**
     * Borrows the band for the moment it takes. Fails with [ErrorCode.UNSUPPORTED] when no band is paired, and with
     * the reason `not_set_up` when only the Display holds it ([BandStatus.held] false).
     */
    public val BAND_BUZZ: Method<BuzzRequest, Unit> = Method(
        "band.buzz", Scope.BAND, 1,
        "Vibrates the Neural Band.",
        BuzzRequest.serializer(), Unit.serializer(),
    )

    /** A second show replaces the text on the Display. Fails with [ErrorCode.UNSUPPORTED] on glasses without one. */
    public val DISPLAY_PROMPTER_SHOW: Method<PrompterRequest, Unit> = Method(
        "display.prompter.show", Scope.DISPLAY, 1,
        "Shows a script on the Display's teleprompter.",
        PrompterRequest.serializer(), Unit.serializer(),
    )

    public val DISPLAY_PROMPTER_CLOSE: Method<Unit, Unit> = Method(
        "display.prompter.close", Scope.DISPLAY, 1,
        "Closes the Display's teleprompter.",
        Unit.serializer(), Unit.serializer(),
    )

    /**
     * Shows a layout on the Display, as a page of Visor's that fills the screen, and replaces the one shown before. The
     * page opens when the first layout comes, and later ones update it in place. Fails with [ErrorCode.UNSUPPORTED] on
     * glasses without a display.
     */
    public val DISPLAY_LAYOUT_SHOW: Method<Layout, Unit> = Method(
        "display.layout.show", Scope.DISPLAY, 1,
        "Shows a layout of text, images and buttons on the Display.",
        Layout.serializer(), Unit.serializer(),
    )

    /**
     * Puts a card on the Display home's Briefing, after Meta's own, or replaces the app's card with the same id. It
     * stays, whether or not the app runs, until [DISPLAY_CARDS_REMOVE]; the Display shows a change within about a
     * minute. Fails with [ErrorCode.INVALID_PARAMS] for an empty id or name, or a name over [BriefingCard.MAX_NAME]
     * characters.
     */
    public val DISPLAY_CARDS_SET: Method<BriefingCard, Unit> = Method(
        "display.cards.set", Scope.DISPLAY, 1,
        "Puts a card of the app's on the Display home's Briefing.",
        BriefingCard.serializer(), Unit.serializer(),
    )

    /** Takes the app's card [CardRemoval.id] off the Briefing; nothing happens when there is none. */
    public val DISPLAY_CARDS_REMOVE: Method<CardRemoval, Unit> = Method(
        "display.cards.remove", Scope.DISPLAY, 1,
        "Takes one of the app's cards off the Display home's Briefing.",
        CardRemoval.serializer(), Unit.serializer(),
    )

    /** Empties the page, and stops serving it. The wearer leaves it as any other app. */
    public val DISPLAY_LAYOUT_CLOSE: Method<Unit, Unit> = Method(
        "display.layout.close", Scope.DISPLAY, 1,
        "Empties the layout page on the Display.",
        Unit.serializer(), Unit.serializer(),
    )

    /**
     * Answers a [VoiceRequest]: the glasses say [VoiceReply.text] in their own voice. Fails with
     * [ErrorCode.INVALID_PARAMS] and reason `expired` when the question was answered already or the glasses gave up
     * on it: they wait about 20 seconds.
     */
    public val VOICE_REPLY: Method<VoiceReply, Unit> = Method(
        "voice.reply", Scope.VOICE, 1,
        "Answers a question the wearer asked the app, in the glasses' own voice.",
        VoiceReply.serializer(), Unit.serializer(),
    )

    /**
     * The glasses say [SpeakRequest.text] in their own voice now, unasked: an announcement, not an answer. Fails with
     * [ErrorCode.INVALID_PARAMS] for empty text or text over [SpeakRequest.MAX_LENGTH] characters.
     */
    public val VOICE_SPEAK: Method<SpeakRequest, Unit> = Method(
        "voice.speak", Scope.VOICE, 1,
        "Says text in the glasses' own voice, unasked.",
        SpeakRequest.serializer(), Unit.serializer(),
    )

    /** Answers a [ToolCall]. Fails like [VOICE_REPLY] once the model stopped waiting, after 15 seconds. */
    public val ASSISTANT_TOOLS_ANSWER: Method<ToolAnswer, Unit> = Method(
        "assistant.tools.answer", Scope.ASSISTANT, 1,
        "Answers the assistant's call of one of the app's tools.",
        ToolAnswer.serializer(), Unit.serializer(),
    )

    /**
     * Answers with the turn once the assistant answered, within about a minute. The glasses say nothing and need not be
     * connected. Visor keeps the turn with the person's own. Fails with [ErrorCode.INVALID_PARAMS] for empty text or
     * text over [Question.MAX_LENGTH] characters, and with the reason `not_found` for a conversation the app did not
     * start or the person deleted; with [ErrorCode.UNSUPPORTED] and the reason `no_model` when the person set up no
     * model; with [ErrorCode.BUSY] while the app's last question still waits; and with [ErrorCode.FAILED] when the model
     * did not answer.
     */
    public val ASSISTANT_ASK: Method<Question, AssistantTurn> = Method(
        "assistant.ask", Scope.QUESTIONS, 3,
        "Asks the assistant a question of the app's own and returns its answer as text.",
        Question.serializer(), AssistantTurn.serializer(),
    )

    /**
     * The turns kept on the phone, newest first. Visor keeps them until the person deletes them. Fails with
     * [ErrorCode.INVALID_PARAMS] for a limit outside 1 to [HistoryQuery.MAX_LIMIT].
     */
    public val ASSISTANT_HISTORY: Method<HistoryQuery, List<AssistantTurn>> = Method(
        "assistant.history", Scope.CONVERSATIONS, 1,
        "Returns the questions asked of the assistant and its answers, newest first.",
        HistoryQuery.serializer(), ListSerializer(AssistantTurn.serializer()),
    )

    /** Fails with [ErrorCode.UNSUPPORTED] on glasses without a display, which show no notifications of apps. */
    public val NOTIFY_POST: Method<Notice, Unit> = Method(
        "notify.post", Scope.NOTIFY, 1,
        "Shows a notification on the Display, or replaces the app's one with the same id.",
        Notice.serializer(), Unit.serializer(),
    )

    public val NOTIFY_REMOVE: Method<NoticeRemoval, Unit> = Method(
        "notify.remove", Scope.NOTIFY, 1,
        "Takes one of the app's notifications away from the Display.",
        NoticeRemoval.serializer(), Unit.serializer(),
    )

    /** The settings Visor knows, as last read from the glasses, in the order of their groups. */
    public val SETTINGS_LIST: Method<SettingsQuery, List<GlassesSetting>> = Method(
        "settings.list", Scope.SETTINGS, 1,
        "Lists the glasses' settings with their values, labels, choices and whether apps may change them.",
        SettingsQuery.serializer(), ListSerializer(GlassesSetting.serializer()),
    )

    /** Fails with [ErrorCode.INVALID_PARAMS], reason `unknown_key`, for a key Visor does not know. */
    public val SETTINGS_GET: Method<SettingKey, GlassesSetting> = Method(
        "settings.get", Scope.SETTINGS, 1,
        "Returns one of the glasses' settings.",
        SettingKey.serializer(), GlassesSetting.serializer(),
    )

    /**
     * Returns the setting with [GlassesSetting.pending] true: the glasses report it again within seconds, on
     * [Topics.SETTINGS_CHANGES]. Glasses with no settings store (audio-only ones) cannot report it: there the setting
     * comes back with the new value and pending false. Fails with [ErrorCode.INVALID_PARAMS], reason `unknown_key` or
     * `invalid_value`, and with [ErrorCode.REFUSED], reason `read_only`, for a setting apps may not change.
     */
    public val SETTINGS_SET: Method<SettingWrite, GlassesSetting> = Method(
        "settings.set", Scope.SETTINGS, 1,
        "Changes one of the glasses' settings.",
        SettingWrite.serializer(), GlassesSetting.serializer(),
    )

    /**
     * Fails with [ErrorCode.UNSUPPORTED] while Developer mode is off in Visor, and with [ErrorCode.REFUSED] for the
     * services Visor keeps to itself: identity and ownership (36), the link's authentication (54 and 79), updates (29).
     */
    public val RAW_SEND: Method<RawSend, Unit> = Method(
        "raw.send", Scope.RAW, 1,
        "Sends one message to a service of the glasses, as it is.",
        RawSend.serializer(), Unit.serializer(),
    )

    /** Every method, in the order of the reference. */
    public val all: List<Method<*, *>> = listOf(
        HELLO,
        GLASSES_STATUS, GLASSES_PAIRS, GLASSES_SELECT,
        CAMERA_PHOTO, CAMERA_VIDEO_START, CAMERA_VIDEO_STOP, CAMERA_LIVE_PHOTO,
        CAPTURES_LIST, CAPTURES_IMPORT,
        BAND_STATUS, BAND_BUZZ,
        DISPLAY_PROMPTER_SHOW, DISPLAY_PROMPTER_CLOSE, DISPLAY_LAYOUT_SHOW, DISPLAY_LAYOUT_CLOSE,
        DISPLAY_CARDS_SET, DISPLAY_CARDS_REMOVE,
        VOICE_REPLY, VOICE_SPEAK,
        ASSISTANT_TOOLS_ANSWER, ASSISTANT_ASK, ASSISTANT_HISTORY,
        NOTIFY_POST, NOTIFY_REMOVE,
        SETTINGS_LIST, SETTINGS_GET, SETTINGS_SET,
        RAW_SEND,
    )
}

/** Every topic Visor streams. A topic without params takes [Unit]. */
public object Topics {
    /** Sends the status at once, then each change. */
    public val GLASSES_STATUS: Topic<Unit, GlassesStatus> = Topic(
        "glasses.status", Scope.STATE, 1,
        "The glasses' status now, then each change.",
        Unit.serializer(), GlassesStatus.serializer(),
    )

    /** Sends the list at once, then each time a pair is added, renamed, removed or made active. */
    public val GLASSES_PAIRS: Topic<Unit, List<GlassesPair>> = Topic(
        "glasses.pairs", Scope.PAIRS, 1,
        "Every pair of glasses set up in Visor, now and on each change.",
        Unit.serializer(), ListSerializer(GlassesPair.serializer()),
    )

    /**
     * Each touch of the touchpad and each press of a button, as the glasses report it to the phone. The glasses still
     * act on it as they always do: a tap still pauses the music, unless the request keeps it. The Display's touches, the
     * band's and kept ones need the glasses set up for apps, which Visor asks the person once: the stream ends with
     * REFUSED, reason `setup_declined`, when they say no.
     */
    public val GLASSES_INPUTS: Topic<InputsRequest, GlassesInput> = Topic(
        "glasses.inputs", Scope.INPUTS, 1,
        "Each touch of the glasses' touchpad, each press of their buttons, and the Display's navigation.",
        InputsRequest.serializer(), GlassesInput.serializer(),
    )

    /**
     * The glasses' motion sensors at the rate asked for, while collected, with nothing on their screen. Ends with
     * [ErrorCode.INVALID_PARAMS] for a rate not in [MotionRequest.RATES].
     */
    public val GLASSES_MOTION: Topic<MotionRequest, MotionSample> = Topic(
        "glasses.motion", Scope.MOTION, 1,
        "The glasses' accelerometer, gyroscope, magnetometer and orientation, sample by sample.",
        MotionRequest.serializer(), MotionSample.serializer(),
    )

    /** Sends each capture once. After Visor restarts, it sends again the ones still waiting. */
    public val CAPTURES_AVAILABLE: Topic<Unit, Capture> = Topic(
        "captures.available", Scope.CAMERA, 1,
        "Each new photo or video on the glasses that the phone does not have yet.",
        Unit.serializer(), Capture.serializer(),
    )

    /** Covers every import, also those Visor starts on its own. */
    public val CAPTURES_PROGRESS: Topic<Unit, CaptureProgress> = Topic(
        "captures.progress", Scope.CAMERA, 1,
        "Each import's progress, at most once per whole percent.",
        Unit.serializer(), CaptureProgress.serializer(),
    )

    /** Covers every import, also those Visor starts on its own. */
    public val CAPTURES_IMPORTED: Topic<Unit, Capture> = Topic(
        "captures.imported", Scope.CAMERA, 1,
        "Each capture that reaches the phone's gallery.",
        Unit.serializer(), Capture.serializer(),
    )

    public val CAPTURES_FAILED: Topic<Unit, CaptureFailure> = Topic(
        "captures.failed", Scope.CAMERA, 1,
        "Each import that did not finish.",
        Unit.serializer(), CaptureFailure.serializer(),
    )

    /** Sends the status at once, then each change. */
    public val BAND_STATUS: Topic<Unit, BandStatus> = Topic(
        "band.status", Scope.BAND, 1,
        "The Neural Band's status now, then each change.",
        Unit.serializer(), BandStatus.serializer(),
    )

    /** The clicks on the app's own layout, while it shows. Only the app that showed the layout gets them. */
    public val DISPLAY_LAYOUT_CLICKS: Topic<Unit, LayoutClick> = Topic(
        "display.layout.clicks", Scope.DISPLAY, 1,
        "Each click on a button or box of the layout the app shows.",
        Unit.serializer(), LayoutClick.serializer(),
    )

    /**
     * The clicks on buttons and boxes with an id in the details of the app's Briefing cards. Only the app that owns
     * the card gets them, whether or not it runs a layout.
     */
    public val DISPLAY_CARDS_CLICKS: Topic<Unit, CardClick> = Topic(
        "display.cards.clicks", Scope.DISPLAY, 1,
        "Each click on a button or box with an id in the detail of one of the app's Briefing cards.",
        Unit.serializer(), CardClick.serializer(),
    )

    /**
     * Whether the app's layout shows: now, then each change. It goes when the wearer goes back, when another app
     * shows its own, when the app closes it, or when the glasses fail to draw it.
     */
    public val DISPLAY_LAYOUT_STATE: Topic<Unit, LayoutState> = Topic(
        "display.layout.state", Scope.DISPLAY, 1,
        "Whether the app's layout shows, and why it went.",
        Unit.serializer(), LayoutState.serializer(),
    )

    /** The video in the app's layout: starting, playing, paused, ended or failed. */
    public val DISPLAY_VIDEO: Topic<Unit, LayoutVideoEvent> = Topic(
        "display.video", Scope.DISPLAY, 1,
        "Each change of the video in the app's layout.",
        Unit.serializer(), LayoutVideoEvent.serializer(),
    )

    /**
     * The band's gestures, through a session with the Display: the band stays with the Display, which acts on each
     * gesture too, and nothing shows on its screen. A band shared with the phone gives them straight to it. Ends with
     * [ErrorCode.UNSUPPORTED] when no band is paired, and on an iPhone with the reason `not_shared` without sharing.
     */
    public val BAND_GESTURES: Topic<Unit, Gesture> = Topic(
        "band.gestures", Scope.BAND, 1,
        "Every gesture the Neural Band reads, with the band left on the Display.",
        Unit.serializer(), Gesture.serializer(),
    )

    /**
     * The Neural Band's motion sensors at the rate asked for, while collected, each sample with source `band`. Needs a
     * band the person shares with the phone ([BandStatus.shared]): otherwise it ends with [ErrorCode.UNSUPPORTED] and
     * the reason `not_shared`. Ends with [ErrorCode.INVALID_PARAMS] for a rate not in [MotionRequest.RATES].
     */
    public val BAND_MOTION: Topic<MotionRequest, MotionSample> = Topic(
        "band.motion", Scope.MOTION, 1,
        "The Neural Band's accelerometer, gyroscope, magnetometer and orientation, on the wrist, sample by sample.",
        MotionRequest.serializer(), MotionSample.serializer(),
    )

    /**
     * While the app subscribes, the wearer's questions that hold one of its [VoiceOffer.phrases] come to it instead of
     * the assistant's model. Each needs a [Methods.VOICE_REPLY] within about 20 seconds, or the glasses tell the
     * wearer the app did not answer. Ends with [ErrorCode.INVALID_PARAMS] when no phrase has a word in it.
     */
    public val VOICE_REQUESTS: Topic<VoiceOffer, VoiceRequest> = Topic(
        "voice.requests", Scope.VOICE, 1,
        "The wearer's questions that name one of the app's phrases, for the app to answer.",
        VoiceOffer.serializer(), VoiceRequest.serializer(),
    )

    /**
     * What the glasses' microphones hear, as text, one utterance at a time, while subscribed. Visor records the glasses
     * as a Bluetooth headset, never the phone, and the phone's speech recogniser makes the text. Meanwhile the glasses
     * act as a call headset, so music pauses. Visor records only while it may use the microphone: while an app that
     * subscribes is on screen, or Visor is. Ends with [ErrorCode.UNSUPPORTED] and the reason `no_recognizer` (Android
     * 12 or a phone without speech recognition) or `no_permission` (Visor may not record), [ErrorCode.NOT_CONNECTED],
     * [ErrorCode.BUSY] while another app hears in another language, or [ErrorCode.FAILED] with `no_headset` or
     * `recognizer_failed`.
     */
    public val VOICE_TRANSCRIPTS: Topic<TranscriptRequest, Transcript> = Topic(
        "voice.transcripts", Scope.MICROPHONE, 1,
        "What the glasses' microphones hear, as text, one utterance at a time, and as it is spoken when asked.",
        TranscriptRequest.serializer(), Transcript.serializer(),
    )

    /**
     * While the app subscribes, the assistant's model may use its [ToolsOffer.tools], and each call comes here. Each
     * needs a [Methods.ASSISTANT_TOOLS_ANSWER] within 15 seconds. The wearer may get their answer sooner; the tool's then comes
     * to them as a notification. A call that is never answered counts as not confirmed. Ends with [ErrorCode.INVALID_PARAMS] when a tool's
     * name or schema does not fit.
     */
    public val ASSISTANT_TOOLS: Topic<ToolsOffer, ToolCall> = Topic(
        "assistant.tools", Scope.ASSISTANT, 1,
        "Offers the assistant's model the app's tools, and brings each call of one.",
        ToolsOffer.serializer(), ToolCall.serializer(),
    )

    /** Each turn once the assistant has answered it or failed, and again if it is asked again. */
    public val ASSISTANT_TURNS: Topic<Unit, AssistantTurn> = Topic(
        "assistant.turns", Scope.CONVERSATIONS, 1,
        "Brings each question asked of the assistant with its answer, as it is answered.",
        Unit.serializer(), AssistantTurn.serializer(),
    )

    /**
     * The glasses' microphone opening and closing for the assistant, without sound or words: an app can get ready
     * while the wearer still speaks. Subscribing opens no microphone. A lost connection closes what was open.
     */
    public val ASSISTANT_LISTENING: Topic<Unit, Listening> = Topic(
        "assistant.listening", Scope.LISTENING, 2,
        "Tells when the glasses' microphone opens and closes for the assistant, never what it hears.",
        Unit.serializer(), Listening.serializer(),
    )

    /** Each setting the query names, every time its value or its pending state changes. */
    public val SETTINGS_CHANGES: Topic<SettingsQuery, GlassesSetting> = Topic(
        "settings.changes", Scope.SETTINGS, 1,
        "Brings each change of the glasses' settings, whoever made it.",
        SettingsQuery.serializer(), GlassesSetting.serializer(),
    )

    /** Ends with the same failures as [Methods.RAW_SEND]. */
    public val RAW_MESSAGES: Topic<RawFilter, RawMessage> = Topic(
        "raw.messages", Scope.RAW, 1,
        "Every message one service of the glasses sends, as it is.",
        RawFilter.serializer(), RawMessage.serializer(),
    )

    /** Every topic, in the order of the reference. */
    public val all: List<Topic<*, *>> = listOf(
        GLASSES_STATUS, GLASSES_PAIRS, GLASSES_INPUTS, GLASSES_MOTION,
        CAPTURES_AVAILABLE, CAPTURES_PROGRESS, CAPTURES_IMPORTED, CAPTURES_FAILED,
        BAND_STATUS, BAND_GESTURES, BAND_MOTION,
        DISPLAY_LAYOUT_CLICKS, DISPLAY_CARDS_CLICKS, DISPLAY_LAYOUT_STATE, DISPLAY_VIDEO,
        VOICE_REQUESTS, VOICE_TRANSCRIPTS,
        ASSISTANT_TOOLS, ASSISTANT_TURNS, ASSISTANT_LISTENING,
        SETTINGS_CHANGES,
        RAW_MESSAGES,
    )
}
