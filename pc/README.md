# Sessiz Kat PC

Harici paket gerektirmeyen Python/tkinter masaüstü korku oyunu.

## Gereksinimler

- Python 3.8 veya newer
- tkinter (Windows Python kurulumlarında genellikle hazır gelir)

## Çalıştırma

Repo kökünden:

```bash
python pc/sessiz_kat.py
```

Windows'ta `pc/run_windows.bat` dosyasına çift tıklayabilirsin.

## Kontroller

- WASD veya ok tuşları: hareket
- F: fener açıp kapat
- R: koşma modunu açıp kapat
- E: etkileşim
- Enter: başla veya yeniden başla

Amaç: 5 katı geçmek. Her katta üç sigortayı topla, çıkışa git ve E tuşuna bas. Dinleyici kördür; hareket ederken çıkardığın sese doğru gelir. Koşmak daha büyük ses çıkarır. Fener pili tüketir; karanlıkta akıl sağlığın azalır. Mavi noktalar pil veya akıl iksiridir. Her katta canavar daha hızlı ve daha zararlıdır.

## Testler

Repo kökünden:

```bash
python -m unittest pc.test_game_engine
```
