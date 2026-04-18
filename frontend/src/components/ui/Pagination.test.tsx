import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { describe, it, expect, vi } from 'vitest';
import { Pagination } from './Pagination';

describe('Pagination', () => {
  it('renders "Page 1 of 3" for page=0, totalPages=3', () => {
    render(<Pagination page={0} totalPages={3} onPageChange={() => {}} />);
    expect(screen.getByText('Page 1 of 3')).toBeInTheDocument();
  });

  it('disables Previous button on first page', () => {
    render(<Pagination page={0} totalPages={3} onPageChange={() => {}} />);
    expect(screen.getByRole('button', { name: /previous/i })).toBeDisabled();
  });

  it('disables Next button on last page', () => {
    render(<Pagination page={2} totalPages={3} onPageChange={() => {}} />);
    expect(screen.getByRole('button', { name: /next/i })).toBeDisabled();
  });

  it('calls onPageChange(1) when Next is clicked from page 0', async () => {
    const onPageChange = vi.fn();
    render(<Pagination page={0} totalPages={3} onPageChange={onPageChange} />);
    await userEvent.click(screen.getByRole('button', { name: /next/i }));
    expect(onPageChange).toHaveBeenCalledWith(1);
  });
});
