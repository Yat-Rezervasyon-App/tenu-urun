import { useColorScheme } from 'react-native';

/** Geçici değerler. A3 işinde Figma'daki renk, boşluk ve yazı ölçüleriyle değiştirilir. */
const acikRenkler = { zemin: '#FFFFFF', yazi: '#0B1220' };
const koyuRenkler: typeof acikRenkler = { zemin: '#0B1220', yazi: '#FFFFFF' };

export const bosluk = { kucuk: 8, orta: 16, buyuk: 24 };

export function useRenkler() {
  return useColorScheme() === 'dark' ? koyuRenkler : acikRenkler;
}
