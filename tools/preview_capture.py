from pathlib import Path
from playwright.sync_api import sync_playwright
root=Path(__file__).resolve().parent.parent
with sync_playwright() as p:
    browser=p.chromium.launch()
    page=browser.new_page(viewport={"width":1100,"height":760},device_scale_factor=1)
    page.goto((root/'design/preview.html').as_uri())
    page.screenshot(path=str(root/'design/screenshots/ready.png'))
    page.locator('#start').click()
    page.wait_for_timeout(1500)
    assert page.locator('#status-text').get_attribute('text')=='Running'
    page.screenshot(path=str(root/'design/screenshots/running.png'))
    page.locator('#start').click()
    assert page.locator('#status-text').get_attribute('text')=='Paused'
    page.screenshot(path=str(root/'design/screenshots/paused.png'))
    page.locator('#reset').click()
    assert page.locator('#readout-text').get_attribute('text')=='00:00.0'
    page.locator('#one').click()
    assert page.locator('#readout-text').get_attribute('text')=='01:00.0'
    page.screenshot(path=str(root/'design/screenshots/countdown.png'))
    print('Preview: start, pause, reset, countdown selection passed')
    browser.close()
