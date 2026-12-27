/**
 * Modèle Hybride Metarab × FiboTri-Tachkil (MySQL Edition)
 * ========================================================
 * Unifie la scansion binaire 'Arūḍienne de Metarab avec :
 *   1. La séparation authentique des 14 lettres solaires (الشمسية) et 14 lettres lunaires (القمرية),
 *   2. La Logique Modale Tripolaire V = {0, 1, 2, 3, φ} (14 classes M_1..M_14, Article 2),
 *   3. La Projection Surjective π : M -> B (Article 2, Éq. 18),
 *   4. Le Transducteur Sandhi Contextuel (Table 12 & Éq. 20) et l'Automate Minimal d'Al-Khalīl à 3 états.
 */
const ARABE_ALPHABE_CODES: Array<number> = [
  1568, 1569, 1570, 1571, 1572, 1573, 1574, 1575, 1576, 1577, 1578, 1579, 1580,
  1581, 1582, 1583, 1584, 1585, 1586, 1587, 1588, 1589, 1590, 1591, 1592, 1593,
  1594, 1595, 1596, 1597, 1598, 1599, 1600, 1601, 1602, 1603, 1604, 1605, 1606,
  1607, 1608, 1609, 1610
];

// 14 Lettres Lunaires (الحروف القمرية : ا ب ج ح خ ع غ ف ق ك م ه و ي + همزات)
export const ARABE_ALPHABE_LUNAIRE: Array<number> = [
  1569, // ء
  1570, // آ
  1571, // أ
  1572, // ؤ
  1573, // إ
  1574, // ئ
  1575, // ا
  1576, // ب
  1580, // ج
  1581, // ح
  1582, // خ
  1593, // ع
  1594, // غ
  1601, // ف
  1602, // ق
  1603, // ك
  1605, // م
  1607, // ه
  1608, // و
  1609, // ى
  1610  // ي
];

// 14 Lettres Solaires (الحروف الشمسية : ت ث د ذ ر ز س ش ص ض ط ظ ل ن)
export const ARABE_ALPHABE_SOLAIRE: Array<number> = [
  1578, // ت
  1579, // ث
  1583, // د
  1584, // ذ
  1585, // ر
  1586, // ز
  1587, // س
  1588, // ش
  1589, // ص
  1590, // ض
  1591, // ط
  1592, // ظ
  1604, // ل
  1606  // ن
];

const ARABE_ALPHABET: Array<string> = [
  'ء', 'ا', 'ب', 'ت', 'ث', 'ج', 'ح', 'خ', 'د', 'ذ', 'ر', 'ز', 'س', 'ش', 'ص',
  'ض', 'ط', 'ظ', 'ع', 'غ', 'ف', 'ق', 'ك', 'ل', 'م', 'ن', 'ه', 'و', 'ي', 'ة', 'ى'
];

const ARABE_MOUVMT_CODES: Array<number> = [32, 1611, 1612, 1613, 1614, 1615, 1616, 1617, 1618, 1648];

const ARABE_MOUVMT_UN: Array<number> = [1614, 1615, 1616];

const ARABE_MOUVMT_ZERO: Array<number> = [1617, 1618, 1648];

/**
 * Table des 14 Classes Modales Tripolaires M_1..M_14 (FiboTri-Tachkil Article 2)
 * et Projection Surjective π : M -> B (b='1', c='01', d='10', e='010', φ='')
 */
export interface IFiboTriModalSpec {
  classId: number;
  tripolarCode: string;
  binarySymbol: string;
  binaryBitsRtl: string;
  labelAr: string;
}

export const FIBOTRI_MODAL_CLASSES: { [key: number]: IFiboTriModalSpec } = {
  1:  { classId: 1,  tripolarCode: '0',   binarySymbol: 'a', binaryBitsRtl: '0',   labelAr: 'سكون (0)' },
  2:  { classId: 2,  tripolarCode: '1',   binarySymbol: 'b', binaryBitsRtl: '1',   labelAr: 'فتحة (1)' },
  3:  { classId: 3,  tripolarCode: '2',   binarySymbol: 'b', binaryBitsRtl: '1',   labelAr: 'كسرة (2)' },
  4:  { classId: 4,  tripolarCode: '3',   binarySymbol: 'b', binaryBitsRtl: '1',   labelAr: 'ضمة (3)' },
  5:  { classId: 5,  tripolarCode: '10',  binarySymbol: 'c', binaryBitsRtl: '01',  labelAr: 'مد بالفتح / تنوين فتح (10)' },
  6:  { classId: 6,  tripolarCode: '20',  binarySymbol: 'c', binaryBitsRtl: '01',  labelAr: 'مد بالكسر / تنوين كسر (20)' },
  7:  { classId: 7,  tripolarCode: '30',  binarySymbol: 'c', binaryBitsRtl: '01',  labelAr: 'مد بالضم / تنوين ضم (30)' },
  8:  { classId: 8,  tripolarCode: '01',  binarySymbol: 'd', binaryBitsRtl: '10',  labelAr: 'شدة وفتحة (01)' },
  9:  { classId: 9,  tripolarCode: '02',  binarySymbol: 'd', binaryBitsRtl: '10',  labelAr: 'شدة وكسرة (02)' },
  10: { classId: 10, tripolarCode: '03',  binarySymbol: 'd', binaryBitsRtl: '10',  labelAr: 'شدة وضمة (03)' },
  11: { classId: 11, tripolarCode: '010', binarySymbol: 'e', binaryBitsRtl: '010', labelAr: 'شدة ومد/تنوين فتح (010)' },
  12: { classId: 12, tripolarCode: '020', binarySymbol: 'e', binaryBitsRtl: '010', labelAr: 'شدة ومد/تنوين كسر (020)' },
  13: { classId: 13, tripolarCode: '030', binarySymbol: 'e', binaryBitsRtl: '010', labelAr: 'شدة ومد/تنوين ضم (030)' },
  14: { classId: 14, tripolarCode: 'φ',   binarySymbol: 'φ', binaryBitsRtl: '',    labelAr: 'حرف صامت محذوف لفظاً (φ)' }
};

export function validateFibonacciAutomaton(rtlBitSequence: string): boolean {
  // Vérifie l'absence stricte de '00' (iltiqā' as-sākinayn) et de '0' initial
  if (!rtlBitSequence) {
    return true;
  }
  if (rtlBitSequence.endsWith('0')) {
    return false;
  }
  return rtlBitSequence.indexOf('00') === -1;
}

export class Caractere {
  letter?: string;
  binary?: string;
  tripolarCode?: string;
  indice?: number;
  isLettre?: boolean;
  isSpace?: boolean;

  constructor(public caractere?: string, public position?: number) {
    this.letter = caractere;
    this.binary = '';
    this.tripolarCode = '';

    this.indice = ARABE_ALPHABE_CODES.indexOf(this.letter.charCodeAt(0));
    this.isLettre = true;
    this.isSpace = false;
    if (this.indice === -1) {
      this.isLettre = false;
      this.indice = ARABE_MOUVMT_CODES.indexOf(this.letter.charCodeAt(0));
      if (this.letter.charCodeAt(0) === 32) {
        this.isSpace = true;
      }

      const val: number = ARABE_MOUVMT_CODES[this.indice];

      if (ARABE_MOUVMT_UN.filter(e => e === val).length > 0) {
        this.binary = '1';
        this.tripolarCode = val === 1614 ? '1' : val === 1616 ? '2' : '3';
      } else if (ARABE_MOUVMT_ZERO.filter(e => e === val).length > 0) {
        this.binary = '0';
        this.tripolarCode = '0';
      } else {
        this.binary = '01';
        this.tripolarCode = val === 1611 ? '10' : val === 1613 ? '20' : '30';
      }
    } else {
      this.position = position;
    }
  }
}

export class CharcterArab {
  hasPrecedent?: boolean;
  binary?: string;
  tripolarCode?: string;
  nbreChar?: number;
  pas?: number;
  tripplet?: Caractere[];
  isAlef?: boolean;
  isLam?: boolean;

  constructor(arrayChar: string[], hasPrecedent: boolean, public position?: number) {
    this.hasPrecedent = hasPrecedent;
    this.tripplet = new Array();
    this.binary = '';
    this.tripolarCode = '';
    let g = -1;
    const max = 5;
    let retour = false;
    for (let i = 0; i < arrayChar.length; i++) {
      const chArabe = new Caractere(arrayChar[i], position);

      this.nbreChar = position;
      position++;
      if (chArabe.isLettre) {
        this.tripplet.push(chArabe);

        this.isAlef = chArabe.letter.charCodeAt(0) === 1575;
        this.isLam = chArabe.letter.charCodeAt(0) === 1604;

        g++;
        const maxElement = i + max;
        for (let j = i + 1; j < maxElement && j < arrayChar.length; j++) {
          const chArabeMouvmt = new Caractere(arrayChar[j], position);
          this.nbreChar = position;
          if (!chArabeMouvmt.isLettre) {
            this.tripplet.push(chArabeMouvmt);
            this.binary = chArabeMouvmt.binary + this.binary;
            this.tripolarCode = this.tripolarCode + chArabeMouvmt.tripolarCode;
            position++;
            g++;
          } else {
            retour = true;
            break;
          }
        }
        if (retour) {
          break;
        }
      } else {
        break;
      }
      if (this.tripplet.length === max) {
        break;
      }
    }
    this.pas = g;

    if (this.binary === '') {
      this.binary = '0';
      this.tripolarCode = '0';
    }
  }

  public transforms() {
    let t = '';
    if (this.tripplet.length < 2) {
      t = '0';
    } else {
      for (let i = 0; i < this.tripplet.length; i++) {
        const d = this.tripplet[i];
        if (d) {
          t = d.binary + t;
        }
      }
    }
    return t;
  }
}

export class MotArabe {
  binary?: string;
  caracters?: CharcterArab[];

  constructor(text: string, public position?: number) {
    const arrayMot = text.split('');
    this.position = position;
    this.caracters = new Array();
    this.binary = '';
    let hasPrecedent = false;
    let positionChar = 1;

    for (let i = 0; i < arrayMot.length; i++) {
      const chArab = new CharcterArab(arrayMot.slice(i, arrayMot.length), hasPrecedent, positionChar);
      for (let j = 0; j < chArab.tripplet.length; j++) {
        const caractere = chArab.tripplet[j];
        hasPrecedent = true;
        if (caractere && caractere.isSpace) {
          hasPrecedent = false;
          break;
        }
      }

      if (chArab.tripplet.length > 0) {
        this.caracters.push(chArab);
        positionChar = chArab.nbreChar;
        this.binary = chArab.binary + this.binary;
      }
    }

    // Correction FiboTri (Table 12) : assimilation de l'article défini ال (index 2 = lettre après ال)
    if (this.caracters.length > 2 && this.caracters[0].isAlef && this.caracters[1].isLam) {
      const targetCharIdx = this.caracters[2].tripplet[0].indice;
      const val = ARABE_ALPHABE_CODES[targetCharIdx];
      const isSolar = ARABE_ALPHABE_SOLAIRE.indexOf(val) !== -1;

      if (this.position === 1) {
        if (isSolar) {
          this.binary = this.binary.substring(0, this.binary.length - 2) + '1';
        } else {
          this.binary = this.binary.substring(0, this.binary.length - 1) + '1';
        }
      } else {
        if (isSolar) {
          this.binary = this.binary.substring(0, this.binary.length - 2);
        } else {
          this.binary = this.binary.substring(0, this.binary.length - 1);
        }
      }
    }
  }

  public transforms() {
    let t = '';
    for (let i = 0; i < this.caracters.length; i++) {
      t = this.caracters[i].transforms() + t;
    }
    return t;
  }
}

export class Phrase {
  binary?: string;
  mots?: MotArabe[];

  constructor(text: string, public position?: number) {
    const arrayMot = text.split(' ');
    this.position = position;
    this.mots = new Array();
    this.binary = '';
    for (let i = 0; i < arrayMot.length; i++) {
      const motArabe = new MotArabe(arrayMot[i], position);
      this.mots.push(motArabe);
      this.binary = motArabe.binary + this.binary;
      position++;
    }
  }

  public transforms() {
    let t = '';
    for (let i = 0; i < this.mots.length; i++) {
      t = this.mots[i].transforms() + t;
    }
    return t;
  }
}

export class Paragraphe {
  binary?: string;
  phrases?: Phrase[];

  valeurRhythmPart1?: string;
  valeurRhythmPart2 = '';
  isFibonacciValidPart1?: boolean;
  isFibonacciValidPart2?: boolean;

  constructor(part1: string, part2?: string) {
    this.phrases = new Array();
    this.binary = '';
    let position = 1;

    this.phrases.push(new Phrase(part1, position));
    position++;
    if (part2) {
      this.phrases.push(new Phrase(part2, position));
    }
  }

  public transforms() {
    const size = this.phrases.length;
    if (size > 0) {
      this.valeurRhythmPart1 = this.phrases[0].binary;
      this.isFibonacciValidPart1 = validateFibonacciAutomaton(this.valeurRhythmPart1);
    }
    if (size === 2) {
      this.valeurRhythmPart2 = this.phrases[1].binary;
      this.isFibonacciValidPart2 = validateFibonacciAutomaton(this.valeurRhythmPart2);
    }
    this.binary = this.valeurRhythmPart2 + this.valeurRhythmPart1;
  }
}
