@echo off
pushd %~dp0

xcopy .\texturesrc\resource_pack\textures\blocks\ .\tempXXXX\blocks\ /s /y
xcopy .\texturesrc\resource_pack\textures\items\ .\tempXXXX\items\ /s /y
xcopy .\texturesrc_extra\resource_pack\textures\blocks\ .\tempXXXX\blocks\ /s /y
xcopy .\texturesrc_extra\resource_pack\textures\items\ .\tempXXXX\items\ /s /y
rem brarchive cli from https://github.com/bedrock-crustaceans/brarchive/releases
brarchive.exe encode .\tempXXXX --recursive --skip-root
xcopy .\tempXXXX\__brarchive\ ..\app\src\main\assets\textures\ /s /y

copy .\texturesrc\resource_pack\blocks.json .\tempXXXX\blocks_vanilla.json
copy .\texturesrc\resource_pack\textures\flipbook_textures.json .\tempXXXX\flipbook_textures_vanilla.json
copy .\texturesrc\resource_pack\textures\item_texture.json .\tempXXXX\item_texture_vanilla.json
copy .\texturesrc\resource_pack\textures\terrain_texture.json .\tempXXXX\terrain_texture_vanilla.json
copy .\texturesrc_extra\resource_pack\blocks.json .\tempXXXX\blocks_extra.json
copy .\texturesrc_extra\resource_pack\textures\flipbook_textures.json .\tempXXXX\flipbook_textures_extra.json
copy .\texturesrc_extra\resource_pack\textures\item_texture.json .\tempXXXX\item_texture_extra.json
copy .\texturesrc_extra\resource_pack\textures\terrain_texture.json .\tempXXXX\terrain_texture_extra.json
rem py .\merge_json.py
rem copy .\tempXXXX\flipbook_textures.json ..\app\src\main\assets\flipbook_textures.json
rem copy .\tempXXXX\item_texture.json ..\app\src\main\assets\item_texture.json
rem copy .\tempXXXX\terrain_texture.json ..\app\src\main\assets\terrain_texture.json

rem py .\blocks.py
rem py .\items.py
rem py .\entities.py
rem py .\tileentities.py

del /s /q .\tempXXXX\