from odoo import api, fields, models
from odoo.exceptions import ValidationError


class ResPartner(models.Model):
    _inherit = "res.partner"

    game_reservation_ids = fields.One2many("respawn.reservation", "partner_id", string="Reservas")
