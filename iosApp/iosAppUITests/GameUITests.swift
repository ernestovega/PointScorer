import XCTest

/// Drives the shared Compose UI on iOS: Compose `testTag`s are the accessibility identifiers.
/// Run: xcodebuild test -project PointScorer.xcodeproj -scheme PointScorer -destination 'platform=iOS Simulator,name=iPhone 16 Pro'
/// Set TEST_RUNNER_SCREENSHOT_DIR=/some/folder to also save the screenshots as PNG files.
final class GameUITests: XCTestCase {

    private let app = XCUIApplication()

    override func setUp() {
        continueAfterFailure = false
        app.launch()
    }

    private func element(_ id: String) -> XCUIElement {
        app.descendants(matching: .any).matching(identifier: id).firstMatch
    }

    private func label(_ id: String) -> String {
        let node = element(id)
        return node.label.isEmpty ? (node.value as? String ?? "") : node.label
    }

    private func waitForLabel(_ id: String, _ text: String, file: StaticString = #filePath, line: UInt = #line) {
        let predicate = NSPredicate { _, _ in self.label(id) == text }
        let found = XCTNSPredicateExpectation(predicate: predicate, object: nil)
        XCTAssertEqual(XCTWaiter.wait(for: [found], timeout: 10), .completed, "\(id) is '\(label(id))', not '\(text)'", file: file, line: line)
    }

    private func waitUntilStill(_ id: String) {
        var last = CGRect.null
        for _ in 0..<20 {
            let frame = element(id).frame
            if frame == last { return }
            last = frame
            Thread.sleep(forTimeInterval: 0.3)
        }
    }

    private func screenshot(_ name: String) {
        let shot = XCUIScreen.main.screenshot()
        let attachment = XCTAttachment(screenshot: shot)
        attachment.name = name
        attachment.lifetime = .keepAlways
        add(attachment)
        if let dir = ProcessInfo.processInfo.environment["SCREENSHOT_DIR"] {
            let device = UIDevice.current.userInterfaceIdiom == .pad ? "ipad" : "iphone"
            try? shot.pngRepresentation.write(to: URL(fileURLWithPath: dir).appendingPathComponent("\(device)_\(name).png"))
        }
    }

    func testCreateAGameWithFourPlayersAndScore() {
        XCTAssertTrue(element("newGame").waitForExistence(timeout: 20))
        screenshot("history")
        element("newGame").tap()

        XCTAssertTrue(element("morePlayers").waitForExistence(timeout: 10))
        element("morePlayers").tap()
        waitForLabel("playersCount", "3")
        element("morePlayers").tap()
        waitForLabel("playersCount", "4")
        screenshot("new_game")

        // The form is a lazy list: scroll until the create button is there.
        var tries = 0
        while !(element("createGame").exists && element("createGame").isHittable) && tries < 5 {
            app.swipeUp()
            tries += 1
        }
        // A tap while the list is still flinging only stops the fling: wait until it settles.
        waitUntilStill("createGame")
        element("createGame").tap()

        XCTAssertTrue(element("points_3").waitForExistence(timeout: 10))
        waitForLabel("points_0", "100")
        element("up_0").tap()
        element("up_0").tap()
        waitForLabel("points_0", "102")
        element("down_2").tap()
        waitForLabel("points_2", "99")
        screenshot("game_4_players")
    }
}
