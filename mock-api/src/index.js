import express from 'express';
import cors from 'cors';
import morgan from 'morgan';

const app = express();
const PORT = process.env.PORT || 3000;
const REQUIRED_API_KEY = process.env.PDDIKTI_API_KEY || '';

app.use(cors());
app.use(express.json());
app.use(morgan('dev'));

// Optional API key check
app.use((req, res, next) => {
  if (!REQUIRED_API_KEY) return next();
  const auth = req.get('Authorization') || '';
  const token = auth.startsWith('Bearer ') ? auth.slice(7) : '';
  if (token !== REQUIRED_API_KEY) {
    return res.status(401).json({ message: 'Unauthorized' });
  }
  next();
});

// Sample in-memory data
const students = [
  { nim: '2020123456', nama: 'Budi Santoso', perguruanTinggi: 'Universitas X' },
  { nim: '2020987654', nama: 'Sari Wulandari', perguruanTinggi: 'Institut Y' },
];

app.get('/v1/student/:nim', (req, res) => {
  const { nim } = req.params;
  const found = students.find((s) => s.nim.toLowerCase() === String(nim).toLowerCase());
  if (!found) return res.status(404).json({ nim: null, nama: null, perguruanTinggi: null });
  res.json(found);
});

app.listen(PORT, () => {
  console.log(`Mock PDDikti API running on http://localhost:${PORT}`);
});
