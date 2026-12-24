import assert from 'node:assert/strict'
import { existsSync, readFileSync } from 'node:fs'
import { it as test } from 'mocha'

const root = new URL('../../', import.meta.url),
  read = (file) => readFileSync(new URL(file, root), 'utf8'),
  xml = read('plugin.xml'),
  platform = (name) =>
    xml.split(`<platform name="${name}">`)[1].split('</platform>')[0],
  attribute = (text, pattern) => text.match(pattern)[1]

test('package and plugin declare the same identity and platforms', () => {
  const info = JSON.parse(read('package.json'))

  assert.equal(attribute(xml, /<plugin[^>]* id="([^"]+)"/), info.name)
  assert.equal(info.cordova.id, info.name)
  assert.equal(attribute(xml, /<plugin[^>]* version="([^"]+)"/), info.version)
  assert.deepEqual(info.cordova.platforms, ['android', 'ios'])
})

test('the protection starts with the app, without a JavaScript call', () => {
  // Without onload Cordova creates a plugin only on its first JS call.
  for (const name of ['android', 'ios'])
    assert.match(platform(name), /<param name="onload" value="true" \/>/)

  assert.doesNotMatch(xml, /<js-module/)
})

test('registered native classes match the shipped sources', () => {
  const android = platform('android'),
    ios = platform('ios'),
    javaFile = attribute(android, /<source-file src="([^"]+)"/),
    swiftFile = attribute(ios, /<source-file src="([^"]+)"/),
    className = attribute(android, /name="android-package" value="([^"]+)"/),
    packageName = className.slice(0, className.lastIndexOf('.'))

  assert.ok(existsSync(new URL(javaFile, root)))
  assert.ok(existsSync(new URL(swiftFile, root)))
  assert.ok(read(javaFile).includes(`package ${packageName};`))
  assert.equal(
    attribute(android, /target-dir="src\/([^"]+)"/),
    packageName.replaceAll('.', '/')
  )
  assert.ok(
    read(swiftFile).includes(
      `@objc(${attribute(ios, /name="ios-package" value="([^"]+)"/)})`
    )
  )
})
