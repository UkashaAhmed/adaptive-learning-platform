import React, { useState } from 'react';
import {
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Button,
  FormControl,
  InputLabel,
  Select,
  MenuItem,
  Chip,
  Box,
  Typography,
  Alert,
} from '@mui/material';
import { SelectChangeEvent } from '@mui/material/Select';
import axios from 'axios';

interface CreateChildDialogProps {
  open: boolean;
  onClose: () => void;
  onChildCreated: () => void;
}

const neurodivergenceOptions = [
  'ADHD',
  'AUTISM',
  'DYSLEXIA',
  'DYSCALCULIA',
  'DYSGRAPHIA',
  'SENSORY_PROCESSING_DISORDER',
  'EXECUTIVE_FUNCTION_DISORDER',
  'OTHER'
];

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080';

export const CreateChildDialog: React.FC<CreateChildDialogProps> = ({
  open,
  onClose,
  onChildCreated,
}) => {
  const [formData, setFormData] = useState({
    firstName: '',
    lastName: '',
    age: '',
    neurodivergences: [] as string[],
    notes: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
    setError('');
  };

  const handleNeurodivergenceChange = (event: SelectChangeEvent<string[]>) => {
    const value = event.target.value;
    setFormData({
      ...formData,
      neurodivergences: typeof value === 'string' ? value.split(',') : value,
    });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      await axios.post(`${API_BASE_URL}/api/users/children`, {
        firstName: formData.firstName,
        lastName: formData.lastName,
        age: parseInt(formData.age),
        neurodivergences: formData.neurodivergences,
        notes: formData.notes,
      });

      onChildCreated();
      onClose();
      setFormData({
        firstName: '',
        lastName: '',
        age: '',
        neurodivergences: [],
        notes: '',
      });
    } catch (err: any) {
      setError(err.response?.data?.message || 'Failed to create child profile');
    } finally {
      setLoading(false);
    }
  };

  const handleClose = () => {
    onClose();
    setError('');
  };

  return (
    <Dialog open={open} onClose={handleClose} maxWidth="sm" fullWidth>
      <DialogTitle>Create New Learner Profile</DialogTitle>
      <DialogContent>
        {error && (
          <Alert severity="error" sx={{ mb: 2 }}>
            {error}
          </Alert>
        )}

        <Box component="form" onSubmit={handleSubmit}>
          <TextField
            fullWidth
            name="firstName"
            label="First Name"
            value={formData.firstName}
            onChange={handleChange}
            required
            margin="normal"
          />

          <TextField
            fullWidth
            name="lastName"
            label="Last Name"
            value={formData.lastName}
            onChange={handleChange}
            margin="normal"
          />

          <TextField
            fullWidth
            name="age"
            label="Age"
            type="number"
            value={formData.age}
            onChange={handleChange}
            required
            margin="normal"
            inputProps={{ min: 5, max: 14 }}
            helperText="Age must be between 5 and 14"
          />

          <FormControl fullWidth margin="normal">
            <InputLabel>Learning Profile (Optional)</InputLabel>
            <Select
              multiple
              value={formData.neurodivergences}
              onChange={handleNeurodivergenceChange}
              label="Learning Profile (Optional)"
              renderValue={(selected) => (
                <Box sx={{ display: 'flex', flexWrap: 'wrap', gap: 0.5 }}>
                  {selected.map((value) => (
                    <Chip key={value} label={value} size="small" />
                  ))}
                </Box>
              )}
            >
              {neurodivergenceOptions.map((option) => (
                <MenuItem key={option} value={option}>
                  {option.replace(/_/g, ' ')}
                </MenuItem>
              ))}
            </Select>
          </FormControl>

          <TextField
            fullWidth
            name="notes"
            label="Notes (Optional)"
            value={formData.notes}
            onChange={handleChange}
            margin="normal"
            multiline
            rows={3}
            helperText="Any additional information about learning preferences or needs"
          />
        </Box>
      </DialogContent>
      <DialogActions>
        <Button onClick={handleClose}>Cancel</Button>
        <Button
          onClick={handleSubmit}
          variant="contained"
          disabled={loading || !formData.firstName || !formData.age}
        >
          {loading ? 'Creating...' : 'Create Profile'}
        </Button>
      </DialogActions>
    </Dialog>
  );
};